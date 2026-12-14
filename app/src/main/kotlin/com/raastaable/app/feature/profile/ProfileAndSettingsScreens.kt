package com.raastaable.app.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raastaable.core.ai.ModelInfoSnapshot
import com.raastaable.core.ai.ModelRuntimeState
import com.raastaable.core.data.preferences.ThemePreference
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.components.RaastaSecondaryButton
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.ConsentRecord
import com.raastaable.core.domain.model.ConsentType
import com.raastaable.core.domain.model.MobilityAidType
import com.raastaable.core.domain.model.MobilityProfile
import com.raastaable.core.domain.model.SyncQueueSummary
import com.raastaable.core.domain.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccessibilityProfileScreen(
    existing: MobilityProfile?,
    onSave: (
        aid: MobilityAidType,
        maxSlope: Float,
        preferRamps: Boolean,
        avoidStairs: Boolean,
        avoidKerbs: Boolean,
        maxKerbCm: Float,
        simplified: Boolean,
        emphasize: Boolean
    ) -> Unit,
    onBack: () -> Unit
) {
    var aid by remember(existing) { mutableStateOf(existing?.mobilityAidType ?: MobilityAidType.MANUAL_WHEELCHAIR) }
    var maxSlope by remember(existing) { mutableFloatStateOf(existing?.maxAcceptableSlopePercent ?: 6f) }
    var maxKerb by remember(existing) { mutableFloatStateOf(existing?.maxKerbHeightCm ?: 3f) }
    var preferRamps by remember(existing) { mutableStateOf(existing?.preferRamps ?: true) }
    var avoidStairs by remember(existing) { mutableStateOf(existing?.avoidStairs ?: true) }
    var avoidKerbs by remember(existing) { mutableStateOf(existing?.avoidHighKerbs ?: true) }
    var simplified by remember(existing) { mutableStateOf(existing?.simplifiedListMode ?: false) }
    var emphasize by remember(existing) { mutableStateOf(existing?.emphasizeAccessibilityInfo ?: true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility Profile") },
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
            Text("Mobility Aid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MobilityAidType.entries.forEach { type ->
                    FilterChip(
                        selected = aid == type,
                        onClick = { aid = type },
                        label = { Text(type.displayName) }
                    )
                }
            }

            RaastaCard {
                Text("Max Acceptable Slope: ${maxSlope.toInt()}%", style = MaterialTheme.typography.titleMedium)
                Slider(value = maxSlope, onValueChange = { maxSlope = it }, valueRange = 2f..12f)
                Spacer(Modifier.height(8.dp))
                Text("Max Kerb Height: ${maxKerb.toInt()} cm", style = MaterialTheme.typography.titleMedium)
                Slider(value = maxKerb, onValueChange = { maxKerb = it }, valueRange = 0f..10f)
            }

            RaastaCard {
                ToggleRow("Prefer Usable Ramps", preferRamps) { preferRamps = it }
                ToggleRow("Avoid Stairs", avoidStairs) { avoidStairs = it }
                ToggleRow("Avoid High Kerbs", avoidKerbs) { avoidKerbs = it }
                ToggleRow("Simplified Step-by-Step Mode", simplified) { simplified = it }
                ToggleRow("Emphasize Accessibility Info", emphasize) { emphasize = it }
            }

            RaastaPrimaryButton(
                text = "Save Mobility Preferences",
                onClick = { onSave(aid, maxSlope, preferRamps, avoidStairs, avoidKerbs, maxKerb, simplified, emphasize) }
            )
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserProfile?,
    onOpenAccessibilityProfile: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenSyncStatus: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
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
                .padding(RaastaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RaastaCard {
                Text(user?.displayName ?: "Guest Navigator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (user?.isGuest == true) "Guest Mode (Local-only)" else user?.email ?: "No email",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RaastaSecondaryButton("Edit Accessibility Profile", onClick = onOpenAccessibilityProfile)
            RaastaSecondaryButton("Privacy & Consents", onClick = onOpenPrivacy)
            RaastaSecondaryButton("Offline & Sync Status", onClick = onOpenSyncStatus)
            RaastaSecondaryButton("Sign Out / Switch Account", onClick = onSignOut)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themePreference: ThemePreference,
    onThemeChange: (ThemePreference) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenModelInfo: () -> Unit,
    onOpenSyncStatus: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
                .padding(RaastaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RaastaCard {
                Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemePreference.entries.forEach { pref ->
                        FilterChip(
                            selected = themePreference == pref,
                            onClick = { onThemeChange(pref) },
                            label = { Text(pref.name) }
                        )
                    }
                }
            }
            RaastaSecondaryButton("Privacy & Permissions", onClick = onOpenPrivacy)
            RaastaSecondaryButton("Offline & Sync Status", onClick = onOpenSyncStatus)
            RaastaSecondaryButton("AI Model Information", onClick = onOpenModelInfo)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPermissionsScreen(
    consents: List<ConsentRecord>,
    onToggleConsent: (ConsentType, Boolean) -> Unit,
    onDeleteLocalData: () -> Unit,
    onBack: () -> Unit
) {
    val map = consents.associateBy { it.consentType }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy & Permissions") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RaastaCard {
                ConsentType.entries.forEach { type ->
                    val granted = map[type]?.granted ?: false
                    ToggleRow(
                        label = type.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                        checked = granted,
                        onCheckedChange = { onToggleConsent(type, it) }
                    )
                }
            }
            RaastaPrimaryButton(
                text = "Delete All Local User Data",
                icon = Icons.Rounded.DeleteForever,
                onClick = onDeleteLocalData
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineSyncStatusScreen(
    summary: SyncQueueSummary,
    isFirebaseConfigured: Boolean,
    isBusy: Boolean,
    onSyncNow: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline & Sync Status") },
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
                .padding(RaastaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RaastaCard {
                Text("Room Local Database", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Source of truth: Active (Schema v2)", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("Pending uploads: ${summary.pendingCount}")
                Text("Failed/retrying: ${summary.failedCount}")
                Text("Firebase project configured: ${if (isFirebaseConfigured) "Yes" else "No (add app/google-services.json)"}")
            }
            RaastaPrimaryButton(
                text = if (isBusy) "Syncing..." else "Sync Pending Queue Now",
                icon = Icons.Rounded.Sync,
                enabled = !isBusy,
                onClick = onSyncNow
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelInfoScreen(
    modelInfo: ModelInfoSnapshot?,
    onReinitialize: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Model Information") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RaastaCard {
                Text("LiteRT BarrierDetectionEngine", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                val stateLabel = when (val st = modelInfo?.state) {
                    is ModelRuntimeState.Ready -> "Ready (${st.delegateUsed})"
                    is ModelRuntimeState.ModelNotInstalled -> "Not Installed (${st.expectedAssetPath})"
                    is ModelRuntimeState.Error -> "Error: ${st.message}"
                    else -> "Uninitialized"
                }
                Text("Runtime State: $stateLabel")
                Text("Model File: ${modelInfo?.modelFileName ?: "raastaable_barriers.tflite"}")
                Text("Version: ${modelInfo?.version ?: "uninstalled"}")
                Text("SHA-256: ${modelInfo?.sha256Checksum ?: "N/A"}")
                Text("CPU Fallback: Supported")
            }
            RaastaCard {
                Text("Supported Barrier Classes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                (modelInfo?.labels ?: emptyList()).forEach { label ->
                    Text("• $label", style = MaterialTheme.typography.bodyMedium)
                }
            }
            RaastaSecondaryButton(
                text = "Re-check Model Asset",
                onClick = onReinitialize
            )
        }
    }
}
