package com.raastaable.app.feature.dashboard

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AccessibleForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raastaable.core.ai.ModelRuntimeState
import com.raastaable.core.designsystem.components.AccessibilityStatusBadge
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaStatusBanner
import com.raastaable.core.designsystem.theme.RaastaColors
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.SyncQueueSummary
import com.raastaable.core.domain.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    user: UserProfile?,
    mobilityProfile: MobilityProfile?,
    syncSummary: SyncQueueSummary,
    modelState: ModelRuntimeState,
    observationCount: Int,
    onScanSurroundings: () -> Unit,
    onReportBarrier: () -> Unit,
    onExploreMap: () -> Unit,
    onPlanRoute: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSyncStatus: () -> Unit,
    onOpenModelInfo: () -> Unit,
    onOpenAccessibilityProfile: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val firstName = user?.displayName?.substringBefore(" ") ?: "Navigator"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Hi $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Where do you want to go?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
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
            // Search Bar Trigger -> opens Route Planner
            Surface(
                onClick = onPlanRoute,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Search location, e.g. Metro, Market...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2x2 Pastel Quick-Action Grid matching RaastaAble design
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PastelActionTile(
                    title = "Accessible Route",
                    subtitle = "Wheelchair-friendly navigation",
                    icon = Icons.Rounded.Directions,
                    tileColor = if (dark) RaastaColors.MintTileDark else RaastaColors.MintTileLight,
                    iconColor = if (dark) RaastaColors.AccessibleDark else RaastaColors.MintIconLight,
                    onClick = onPlanRoute,
                    modifier = Modifier.weight(1f)
                )
                PastelActionTile(
                    title = "Scan Path",
                    subtitle = "Use camera to detect obstacles",
                    icon = Icons.Rounded.CameraAlt,
                    tileColor = if (dark) RaastaColors.LavenderTileDark else RaastaColors.LavenderTileLight,
                    iconColor = if (dark) Color(0xFFA78BFA) else RaastaColors.LavenderIconLight,
                    onClick = onScanSurroundings,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PastelActionTile(
                    title = "Report Issue",
                    subtitle = "Stairs, broken path, no ramp",
                    icon = Icons.Rounded.Warning,
                    tileColor = if (dark) RaastaColors.PeachTileDark else RaastaColors.PeachTileLight,
                    iconColor = if (dark) RaastaColors.BarrierDark else RaastaColors.PeachIconLight,
                    onClick = onReportBarrier,
                    modifier = Modifier.weight(1f)
                )
                PastelActionTile(
                    title = "Community",
                    subtitle = "See and verify street updates",
                    icon = Icons.Rounded.Groups,
                    tileColor = if (dark) RaastaColors.SkyTileDark else RaastaColors.SkyTileLight,
                    iconColor = if (dark) Color(0xFF60A5FA) else RaastaColors.SkyIconLight,
                    onClick = onExploreMap,
                    modifier = Modifier.weight(1f)
                )
            }

            // Recent / Verified Corridor Card
            Text(
                text = "Recent Places",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            RaastaCard(onClick = onExploreMap) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Connaught Place Inner Circle",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "165 m • Ramp North • $observationCount local report(s)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AccessibilityStatusBadge(state = AccessibilityState.VERIFIED_ACCESSIBLE)
                }
            }

            // Mobility Profile Strip
            RaastaCard(onClick = onOpenAccessibilityProfile) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.AccessibleForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = mobilityProfile?.mobilityAidType?.displayName ?: "Configure Mobility Profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (mobilityProfile != null) {
                                    "Max slope ${mobilityProfile.maxAcceptableSlopePercent}% • Max kerb ${mobilityProfile.maxKerbHeightCm.toInt()} cm"
                                } else {
                                    "Tap to set wheelchair, slope, and kerb limits"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Sync & AI Status Strip
            RaastaStatusBanner(
                title = if (syncSummary.pendingCount > 0 || syncSummary.failedCount > 0) {
                    "${syncSummary.pendingCount + syncSummary.failedCount} Pending Sync"
                } else {
                    "Offline Storage & AI Status"
                },
                subtitle = when (modelState) {
                    is ModelRuntimeState.Ready -> "AI Ready (${modelState.modelVersion}) • Local DB active"
                    is ModelRuntimeState.ModelNotInstalled -> "AI Model not installed (manual reporting active)"
                    is ModelRuntimeState.Error -> "AI Error: ${modelState.message}"
                    ModelRuntimeState.Uninitialized -> "Initializing AI engine..."
                },
                icon = if (syncSummary.pendingCount > 0) Icons.Rounded.CloudQueue else Icons.Rounded.CloudDone,
                tint = MaterialTheme.colorScheme.primary,
                background = MaterialTheme.colorScheme.surface,
                actionLabel = "Sync",
                onAction = onOpenSyncStatus
            )
        }
    }
}

@Composable
private fun PastelActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tileColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = tileColor,
        modifier = modifier
            .height(136.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$title. $subtitle"
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = iconColor,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}
