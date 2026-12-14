package com.raastaable.core.domain.navigation

import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.RouteSegment
import java.util.PriorityQueue
import kotlin.math.max

enum class RoutePreferenceMode(val label: String) {
    MOST_ACCESSIBLE("Most Accessible"),
    SHORTEST("Shortest"),
    ALTERNATIVE("Alternative")
}

data class SegmentScore(
    val segmentId: String,
    val accessibilityScore: Double, // 0..100 (higher = better)
    val traversalCost: Double,      // graph edge weight (lower = preferred)
    val warnings: List<String>
)

data class RouteOption(
    val mode: RoutePreferenceMode,
    val segments: List<RouteSegment>,
    val totalDistanceMeters: Double,
    val estimatedMinutes: Int,
    val overallAccessibilityScore: Double,
    val unknownSegmentCount: Int,
    val barrierSegmentCount: Int,
    val explanation: String,
    val uncertaintyDisclosure: String,
    val warnings: List<String>
)

class RouteScorer {
    fun scoreSegment(
        segment: RouteSegment,
        profile: MobilityProfile,
        nowUtcMillis: Long
    ): SegmentScore {
        var score = 100.0
        val warnings = mutableListOf<String>()

        // 1. Explicit state penalties — UNKNOWN never gets a free pass
        when (segment.accessibilityState) {
            AccessibilityState.VERIFIED_ACCESSIBLE -> Unit
            AccessibilityState.NEEDS_REVERIFICATION -> {
                score -= 22.0
                warnings += "${segment.name}: Needs re-verification"
            }
            AccessibilityState.UNKNOWN -> {
                score -= 35.0
                warnings += "${segment.name}: Unverified footpath condition"
            }
            AccessibilityState.TEMPORARILY_BLOCKED -> {
                score -= 60.0
                warnings += "${segment.name}: Temporarily blocked"
            }
            AccessibilityState.REPORTED_BARRIER -> {
                score -= 70.0
                warnings += "${segment.name}: Reported barrier"
            }
        }

        // 2. Stairs & kerb checks
        if (segment.hasStairs) {
            if (profile.avoidStairs) {
                score -= 75.0
                warnings += "${segment.name}: Contains stairs"
            } else {
                score -= 25.0
            }
        }

        if (segment.kerbHeightCm > profile.maxKerbHeightCm) {
            val excess = segment.kerbHeightCm - profile.maxKerbHeightCm
            val penalty = if (profile.avoidHighKerbs) 20.0 + excess * 2.5 else excess * 1.2
            score -= penalty
            warnings += "${segment.name}: High kerb (${segment.kerbHeightCm.toInt()} cm)"
        }

        // 3. Slope check
        if (segment.slopePercent > profile.maxAcceptableSlopePercent) {
            val excessSlope = segment.slopePercent - profile.maxAcceptableSlopePercent
            score -= (15.0 + excessSlope * 4.0)
            warnings += "${segment.name}: Steep slope (${segment.slopePercent}%)"
        }

        // 4. Ramp preference
        if (profile.preferRamps) {
            if (segment.hasRamp && segment.rampUsable) {
                score += 6.0
            } else if (segment.kerbHeightCm > 3f && !segment.hasRamp) {
                score -= 18.0
                warnings += "${segment.name}: No usable ramp"
            }
        }

        // 5. Surface quality (0.0..1.0)
        if (segment.surfaceQuality < 0.7f) {
            val damagePenalty = (1.0f - segment.surfaceQuality) * 30.0
            score -= damagePenalty
            warnings += "${segment.name}: Uneven or damaged surface"
        }

        // 6. Active barriers
        if (segment.activeBarrierCount > 0) {
            score -= segment.activeBarrierCount * 15.0
        }

        // 7. Observation freshness decay (after 7 days, confidence decays)
        val lastVerified = segment.lastVerifiedUtcMillis
        if (lastVerified == null) {
            score -= 10.0
        } else {
            val ageDays = ((nowUtcMillis - lastVerified).coerceAtLeast(0L)) / 86_400_000.0
            if (ageDays > 7.0) {
                val decay = ((ageDays - 7.0) * 0.8).coerceAtMost(18.0)
                score -= decay
            }
        }

        // 8. Verification confidence adjustment
        val clampedConfidence = segment.verificationConfidence.coerceIn(0f, 1f)
        score -= (1.0f - clampedConfidence) * 12.0

        val finalScore = score.coerceIn(0.0, 100.0)
        // Lower traversalCost = preferred by Dijkstra
        val accessibilityPenaltyMultiplier = 1.0 + ((100.0 - finalScore) / 20.0)
        val traversalCost = max(1.0, segment.distanceMeters) * accessibilityPenaltyMultiplier

        return SegmentScore(
            segmentId = segment.id,
            accessibilityScore = finalScore,
            traversalCost = traversalCost,
            warnings = warnings
        )
    }
}

class AccessibilityRouteEngine(
    private val scorer: RouteScorer = RouteScorer()
) {
    fun planRoutes(
        segments: List<RouteSegment>,
        startNodeId: String,
        endNodeId: String,
        profile: MobilityProfile,
        nowUtcMillis: Long
    ): List<RouteOption> {
        if (segments.isEmpty() || startNodeId == endNodeId) return emptyList()

        val scoreById = segments.associate { it.id to scorer.scoreSegment(it, profile, nowUtcMillis) }

        val mostAccessible = findPath(
            segments = segments,
            startNodeId = startNodeId,
            endNodeId = endNodeId,
            weightSelector = { seg -> scoreById.getValue(seg.id).traversalCost }
        )

        val shortest = findPath(
            segments = segments,
            startNodeId = startNodeId,
            endNodeId = endNodeId,
            weightSelector = { seg -> max(1.0, seg.distanceMeters) }
        )

        // Alternative: penalize segments used in mostAccessible to surface a distinct path if available
        val primaryIds = mostAccessible.map { it.id }.toSet()
        val alternative = findPath(
            segments = segments,
            startNodeId = startNodeId,
            endNodeId = endNodeId,
            weightSelector = { seg ->
                val base = scoreById.getValue(seg.id).traversalCost
                if (seg.id in primaryIds) base * 1.85 else base
            }
        )

        val options = mutableListOf<RouteOption>()
        if (mostAccessible.isNotEmpty()) {
            options += buildOption(RoutePreferenceMode.MOST_ACCESSIBLE, mostAccessible, scoreById)
        }
        if (shortest.isNotEmpty() && shortest.map { it.id } != mostAccessible.map { it.id }) {
            options += buildOption(RoutePreferenceMode.SHORTEST, shortest, scoreById)
        }
        if (alternative.isNotEmpty() &&
            alternative.map { it.id } != mostAccessible.map { it.id } &&
            alternative.map { it.id } != shortest.map { it.id }
        ) {
            options += buildOption(RoutePreferenceMode.ALTERNATIVE, alternative, scoreById)
        }
        return options
    }

    private fun buildOption(
        mode: RoutePreferenceMode,
        path: List<RouteSegment>,
        scoreById: Map<String, SegmentScore>
    ): RouteOption {
        val totalDistance = path.sumOf { it.distanceMeters }
        val avgScore = if (path.isEmpty()) 0.0 else {
            val weighted = path.sumOf { seg ->
                scoreById.getValue(seg.id).accessibilityScore * max(1.0, seg.distanceMeters)
            }
            weighted / max(1.0, totalDistance)
        }
        val unknownCount = path.count {
            it.accessibilityState == AccessibilityState.UNKNOWN ||
                it.accessibilityState == AccessibilityState.NEEDS_REVERIFICATION
        }
        val barrierCount = path.count {
            it.accessibilityState == AccessibilityState.REPORTED_BARRIER ||
                it.accessibilityState == AccessibilityState.TEMPORARILY_BLOCKED
        }
        val warnings = path.flatMap { scoreById.getValue(it.id).warnings }.distinct()
        // ~45 meters/min wheelchair/assisted urban pace
        val estMinutes = max(1, kotlin.math.ceil(totalDistance / 45.0).toInt())

        val explanation = when (mode) {
            RoutePreferenceMode.MOST_ACCESSIBLE ->
                "Prioritizes verified step-free segments, usable ramps, and lower slopes matching your mobility profile."
            RoutePreferenceMode.SHORTEST ->
                "Minimizes total travel distance (${totalDistance.toInt()} m); review barrier warnings carefully before departing."
            RoutePreferenceMode.ALTERNATIVE ->
                "Provides an alternate corridor avoiding primary segments where barriers or unverified stretches may exist."
        }

        val disclosure = buildString {
            append("Accessibility ratings rely on locally cached and community-verified observations; live street conditions are not guaranteed.")
            if (unknownCount > 0) {
                append(" $unknownCount segment(s) are unverified or need re-verification.")
            }
        }

        return RouteOption(
            mode = mode,
            segments = path,
            totalDistanceMeters = totalDistance,
            estimatedMinutes = estMinutes,
            overallAccessibilityScore = avgScore,
            unknownSegmentCount = unknownCount,
            barrierSegmentCount = barrierCount,
            explanation = explanation,
            uncertaintyDisclosure = disclosure,
            warnings = warnings
        )
    }

    private fun findPath(
        segments: List<RouteSegment>,
        startNodeId: String,
        endNodeId: String,
        weightSelector: (RouteSegment) -> Double
    ): List<RouteSegment> {
        val adj = mutableMapOf<String, MutableList<Pair<String, RouteSegment>>>()
        for (seg in segments) {
            adj.getOrPut(seg.startNodeId) { mutableListOf() }.add(seg.endNodeId to seg)
            // Undirected pedestrian/wheelchair street segments
            adj.getOrPut(seg.endNodeId) { mutableListOf() }.add(seg.startNodeId to seg)
        }

        data class NodeDist(val node: String, val dist: Double)
        val dist = mutableMapOf<String, Double>().withDefault { Double.POSITIVE_INFINITY }
        val prev = mutableMapOf<String, Pair<String, RouteSegment>>()
        val pq = PriorityQueue<NodeDist>(compareBy { it.dist })

        dist[startNodeId] = 0.0
        pq.add(NodeDist(startNodeId, 0.0))

        while (pq.isNotEmpty()) {
            val (u, d) = pq.poll() ?: break
            if (d > dist.getValue(u)) continue
            if (u == endNodeId) break

            for ((v, seg) in adj[u].orEmpty()) {
                val alt = d + weightSelector(seg)
                if (alt < dist.getValue(v)) {
                    dist[v] = alt
                    prev[v] = u to seg
                    pq.add(NodeDist(v, alt))
                }
            }
        }

        if (endNodeId !in prev) return emptyList()
        val path = mutableListOf<RouteSegment>()
        var curr = endNodeId
        while (curr != startNodeId) {
            val (p, seg) = prev[curr] ?: return emptyList()
            path.add(seg)
            curr = p
        }
        return path.reversed()
    }
}
