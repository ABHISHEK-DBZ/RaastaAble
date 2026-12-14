package com.raastaable.app.feature.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raastaable.core.designsystem.components.AccessibilityStatusBadge
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.components.RaastaStatusBanner
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.RouteSegment
import com.raastaable.core.domain.navigation.RouteOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutePlannerScreen(
    segments: List<RouteSegment>,
    mobilityProfile: MobilityProfile?,
    onPlanRoutes: (startNodeId: String, endNodeId: String) -> Unit,
    onBack: () -> Unit
) {
    val nodes = remember(segments) {
        segments.flatMap { listOf(it.startNodeId, it.endNodeId) }.distinct().ifEmpty {
            listOf("CP_GATE_1", "JANPATH_METRO")
        }
    }
    var startNode by remember(nodes) { mutableStateOf(nodes.first()) }
    var endNode by remember(nodes) { mutableStateOf(nodes.last()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wheelchair Route Planner") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(RaastaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(RaastaSpacing.md)
        ) {
            RaastaCard {
                Text("Active Mobility Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = mobilityProfile?.let {
                        "${it.mobilityAidType.displayName} • Max slope ${it.maxAcceptableSlopePercent}% • Avoid stairs: ${it.avoidStairs}"
                    } ?: "Default Manual Wheelchair Profile (Max slope 6%, Avoid stairs)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("Origin Node", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            nodes.forEach { node ->
                FilterChip(
                    selected = startNode == node,
                    onClick = { startNode = node },
                    label = { Text(node.replace('_', ' ')) }
                )
            }

            Text("Destination Node", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            nodes.forEach { node ->
                FilterChip(
                    selected = endNode == node,
                    onClick = { endNode = node },
                    label = { Text(node.replace('_', ' ')) }
                )
            }

            RaastaPrimaryButton(
                text = "Compute Accessible Routes",
                icon = Icons.Rounded.Directions,
                enabled = startNode != endNode,
                onClick = { onPlanRoutes(startNode, endNode) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailsScreen(
    options: List<RouteOption>,
    selectedIndex: Int,
    onSelectOption: (Int) -> Unit,
    onBack: () -> Unit
) {
    var simplifiedView by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Route Recommendations") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(RaastaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(RaastaSpacing.md)
        ) {
            if (options.isEmpty()) {
                RaastaCard {
                    Text("No connected route found between selected nodes in local cache.")
                }
                return@Column
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEachIndexed { idx, opt ->
                    FilterChip(
                        selected = idx == selectedIndex,
                        onClick = { onSelectOption(idx) },
                        label = { Text(opt.mode.label) }
                    )
                }
            }

            val selected = options[selectedIndex.coerceIn(options.indices)]
            val rampCount = selected.segments.count { it.hasRamp && it.rampUsable }
            val stairCount = selected.segments.count { it.hasStairs }
            val surfaceIssueCount = selected.segments.count { it.surfaceQuality < 0.7f }

            RaastaCard {
                Text(
                    text = "${selected.mode.label} • Score ${selected.overallAccessibilityScore.toInt()}/100",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Distance: ${selected.totalDistanceMeters.toInt()} m   •   Est. Time: ${selected.estimatedMinutes} min",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "On this route",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text("• Usable Ramps: $rampCount", style = MaterialTheme.typography.bodyMedium)
                Text("• Stairs: $stairCount", style = MaterialTheme.typography.bodyMedium)
                Text("• Surface Issues: $surfaceIssueCount", style = MaterialTheme.typography.bodyMedium)
                Text("• Unverified Segments: ${selected.unknownSegmentCount}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(selected.explanation, style = MaterialTheme.typography.bodyMedium)
            }

            RaastaStatusBanner(
                title = "Uncertainty & Limitations",
                subtitle = selected.uncertaintyDisclosure,
                icon = Icons.Rounded.Warning,
                tint = MaterialTheme.colorScheme.secondary,
                background = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Simplified Step-by-Step Cards", style = MaterialTheme.typography.titleMedium)
                Switch(checked = simplifiedView, onCheckedChange = { simplifiedView = it })
            }

            selected.segments.forEachIndexed { stepIdx, seg ->
                RaastaCard {
                    Text(
                        text = "Step ${stepIdx + 1}: ${seg.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    AccessibilityStatusBadge(state = seg.accessibilityState)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (simplifiedView) {
                            "Travel ${seg.distanceMeters.toInt()} meters. ${if (seg.hasRamp && seg.rampUsable) "Ramp available." else "No verified ramp."} ${if (seg.hasStairs) "WARNING: Stairs present." else ""}"
                        } else {
                            "${seg.distanceMeters.toInt()} m • Slope ${seg.slopePercent}% • Kerb ${seg.kerbHeightCm.toInt()} cm • Surface ${(seg.surfaceQuality * 100).toInt()}%"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
