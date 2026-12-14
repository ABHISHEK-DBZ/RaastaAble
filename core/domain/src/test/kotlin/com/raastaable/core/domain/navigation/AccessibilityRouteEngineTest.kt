package com.raastaable.core.domain.navigation

import com.google.common.truth.Truth.assertThat
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.RouteSegment
import org.junit.Test

class AccessibilityRouteEngineTest {
    private val now = 1_765_000_000_000L

    private val wheelchairProfile = MobilityProfile(
        id = "mp-1",
        userId = "u-1",
        mobilityAidType = MobilityAidType.MANUAL_WHEELCHAIR,
        maxAcceptableSlopePercent = 6.0f,
        preferRamps = true,
        avoidStairs = true,
        avoidHighKerbs = true,
        maxKerbHeightCm = 3.0f,
        maxDetourMeters = 500,
        simplifiedListMode = false,
        emphasizeAccessibilityInfo = true,
        updatedAtUtc = now
    )

    @Test
    fun `unknown segment never scores higher than verified accessible segment`() {
        val scorer = RouteScorer()
        val verified = RouteSegment(
            id = "s-verified",
            name = "Accessible Ramp Path",
            startNodeId = "A",
            endNodeId = "B",
            startLat = 28.61,
            startLon = 77.20,
            endLat = 28.611,
            endLon = 77.201,
            distanceMeters = 120.0,
            slopePercent = 2.0f,
            hasStairs = false,
            kerbHeightCm = 1.0f,
            hasRamp = true,
            rampUsable = true,
            surfaceQuality = 0.95f,
            accessibilityState = AccessibilityState.VERIFIED_ACCESSIBLE,
            activeBarrierCount = 0,
            verificationConfidence = 0.95f,
            lastVerifiedUtcMillis = now - 3600_000L
        )
        val unknown = verified.copy(
            id = "s-unknown",
            name = "Unverified Alley",
            accessibilityState = AccessibilityState.UNKNOWN,
            hasRamp = false,
            verificationConfidence = 0.0f,
            lastVerifiedUtcMillis = null
        )

        val verifiedScore = scorer.scoreSegment(verified, wheelchairProfile, now)
        val unknownScore = scorer.scoreSegment(unknown, wheelchairProfile, now)

        assertThat(verifiedScore.accessibilityScore).isGreaterThan(unknownScore.accessibilityScore)
        assertThat(unknownScore.warnings).isNotEmpty()
    }

    @Test
    fun `route engine avoids stairs in most accessible route even when shorter`() {
        val engine = AccessibilityRouteEngine()
        val stairsDirect = RouteSegment(
            id = "direct-stairs",
            name = "Footover Bridge Stairs",
            startNodeId = "A",
            endNodeId = "C",
            startLat = 28.61,
            startLon = 77.20,
            endLat = 28.612,
            endLon = 77.202,
            distanceMeters = 80.0,
            slopePercent = 0.0f,
            hasStairs = true,
            kerbHeightCm = 15.0f,
            hasRamp = false,
            rampUsable = false,
            surfaceQuality = 0.8f,
            accessibilityState = AccessibilityState.REPORTED_BARRIER,
            activeBarrierCount = 1,
            verificationConfidence = 0.9f,
            lastVerifiedUtcMillis = now
        )
        val rampLeg1 = stairsDirect.copy(
            id = "ramp-1",
            name = "Main Footpath Ramp",
            startNodeId = "A",
            endNodeId = "B",
            distanceMeters = 110.0,
            hasStairs = false,
            kerbHeightCm = 2.0f,
            hasRamp = true,
            rampUsable = true,
            accessibilityState = AccessibilityState.VERIFIED_ACCESSIBLE,
            activeBarrierCount = 0
        )
        val rampLeg2 = rampLeg1.copy(
            id = "ramp-2",
            name = "Crosswalk Corridor",
            startNodeId = "B",
            endNodeId = "C",
            distanceMeters = 100.0
        )

        val routes = engine.planRoutes(
            segments = listOf(stairsDirect, rampLeg1, rampLeg2),
            startNodeId = "A",
            endNodeId = "C",
            profile = wheelchairProfile,
            nowUtcMillis = now
        )

        assertThat(routes).isNotEmpty()
        val best = routes.first { it.mode == RoutePreferenceMode.MOST_ACCESSIBLE }
        assertThat(best.segments.map { it.id }).containsExactly("ramp-1", "ramp-2").inOrder()
        assertThat(best.barrierSegmentCount).isEqualTo(0)

        val shortest = routes.firstOrNull { it.mode == RoutePreferenceMode.SHORTEST }
        assertThat(shortest).isNotNull()
        assertThat(shortest!!.segments.map { it.id }).containsExactly("direct-stairs")
    }
}
