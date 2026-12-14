package com.raastaable.app.feature.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.raastaable.core.designsystem.components.AccessibilityStatusBadge
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.Barrier
import com.raastaable.core.domain.model.RouteSegment
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilityMapScreen(
    barriers: List<Barrier>,
    segments: List<RouteSegment>,
    onVerifySegment: (String, AccessibilityState) -> Unit,
    onPlanRoute: () -> Unit,
    onReportBarrier: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    // 0 = Peek, 1 = Half, 2 = Full — tap-to-cycle for motor accessibility
    var sheetStage by remember { mutableIntStateOf(0) }
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(16.5)
            controller.setCenter(GeoPoint(28.6328, 77.2197))
        }
    }

    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onPlanRoute) {
                        Icon(Icons.Rounded.Directions, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Route")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .weight(
                        when (sheetStage) {
                            0 -> 0.72f
                            1 -> 0.48f
                            else -> 0.22f
                        }
                    )
                    .fillMaxWidth()
            ) {
                AndroidView(
                    factory = { mapView },
                    update = { view ->
                        view.overlays.clear()
                        segments.forEach { seg ->
                            val poly = Polyline().apply {
                                addPoint(GeoPoint(seg.startLat, seg.startLon))
                                addPoint(GeoPoint(seg.endLat, seg.endLon))
                                outlinePaint.strokeWidth = 10f
                                outlinePaint.color = when (seg.accessibilityState) {
                                    AccessibilityState.VERIFIED_ACCESSIBLE -> android.graphics.Color.rgb(11, 110, 91)
                                    AccessibilityState.REPORTED_BARRIER -> android.graphics.Color.rgb(185, 28, 28)
                                    AccessibilityState.TEMPORARILY_BLOCKED -> android.graphics.Color.rgb(180, 83, 9)
                                    AccessibilityState.NEEDS_REVERIFICATION -> android.graphics.Color.rgb(67, 56, 202)
                                    AccessibilityState.UNKNOWN -> android.graphics.Color.rgb(100, 116, 139)
                                }
                                title = seg.name
                            }
                            view.overlays.add(poly)
                        }
                        barriers.forEach { b ->
                            val marker = Marker(view).apply {
                                position = GeoPoint(b.latitude, b.longitude)
                                title = b.title
                                snippet = "${b.accessibilityState.name}: ${b.notes}"
                            }
                            view.overlays.add(marker)
                        }
                        view.invalidate()
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Explicit 48x48dp one-handed zoom + recenter controls
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { mapView.controller.zoomIn() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Zoom in")
                    }
                    FilledTonalIconButton(
                        onClick = { mapView.controller.zoomOut() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Zoom out")
                    }
                    FilledTonalIconButton(
                        onClick = {
                            mapView.controller.animateTo(GeoPoint(28.6328, 77.2197))
                            mapView.controller.setZoom(16.5)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Recenter map on current corridor")
                    }
                }

                FloatingActionButton(
                    onClick = onReportBarrier,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Report a barrier here")
                }

                // Mandatory OpenStreetMap Attribution
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Accessible Tap-to-Cycle Standard Bottom Sheet
            Surface(
                modifier = Modifier
                    .weight(
                        when (sheetStage) {
                            0 -> 0.28f
                            1 -> 0.52f
                            else -> 0.78f
                        }
                    )
                    .fillMaxWidth(),
                tonalElevation = 2.dp,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 48dp accessible tap-to-cycle handle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { sheetStage = (sheetStage + 1) % 3 }
                            .semantics {
                                contentDescription = "Cycle map details sheet height"
                            }
                            .padding(horizontal = RaastaSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${segments.size} Segments • ${barriers.size} Reported Barriers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (sheetStage == 2) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                contentDescription = null
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = RaastaSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(segments, key = { it.id }) { seg ->
                            RaastaCard {
                                Text(seg.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                AccessibilityStatusBadge(state = seg.accessibilityState)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${seg.distanceMeters.toInt()} m • Slope ${seg.slopePercent}% • Kerb ${seg.kerbHeightCm.toInt()} cm • Ramp: ${if (seg.hasRamp && seg.rampUsable) "Usable" else "None"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (seg.accessibilityState == AccessibilityState.UNKNOWN || seg.accessibilityState == AccessibilityState.NEEDS_REVERIFICATION) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { onVerifySegment(seg.id, AccessibilityState.VERIFIED_ACCESSIBLE) }) {
                                            Text("Verify Accessible")
                                        }
                                        TextButton(onClick = { onVerifySegment(seg.id, AccessibilityState.REPORTED_BARRIER) }) {
                                            Text("Mark Barrier")
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            RaastaPrimaryButton(
                                text = "Plan Wheelchair-Aware Route",
                                icon = Icons.Rounded.Directions,
                                onClick = onPlanRoute
                            )
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
