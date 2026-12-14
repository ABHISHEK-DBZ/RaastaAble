package com.raastaable.app.feature.reporting

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.components.RaastaSecondaryButton
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.AccessibilityState
import com.raastaable.core.domain.model.BarrierType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportBarrierScreen(
    initialBarrierType: BarrierType = BarrierType.BLOCKED_FOOTPATH,
    onSubmitReport: (
        barrierType: BarrierType,
        accessibilityState: AccessibilityState,
        description: String,
        latitude: Double,
        longitude: Double,
        imageUploadConsented: Boolean,
        isPublicSubmission: Boolean
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(initialBarrierType) }
    var selectedState by remember { mutableStateOf(AccessibilityState.REPORTED_BARRIER) }
    var description by remember { mutableStateOf("") }
    var latitude by remember { mutableDoubleStateOf(28.6328) }
    var longitude by remember { mutableDoubleStateOf(77.2197) }
    var locationSourceNote by remember { mutableStateOf("Default corridor coordinates (Connaught Place) — tap Use GPS to update") }
    var imageUploadConsented by remember { mutableStateOf(false) }
    var isPublicSubmission by remember { mutableStateOf(false) }

    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    fun fetchLastLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    latitude = loc.latitude
                    longitude = loc.longitude
                    locationSourceNote = "GPS tagged (${"%.5f".format(latitude)}, ${"%.5f".format(longitude)})"
                } else {
                    locationSourceNote = "GPS fix unavailable indoors; using current map coordinates."
                }
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.any { it }) fetchLastLocation()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Accessibility Barrier") },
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
            Text("Barrier Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BarrierType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.displayName) }
                    )
                }
            }

            Text("Street Condition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    AccessibilityState.REPORTED_BARRIER to "Reported Barrier",
                    AccessibilityState.TEMPORARILY_BLOCKED to "Temporarily Blocked",
                    AccessibilityState.VERIFIED_ACCESSIBLE to "Verified Accessible"
                ).forEach { (state, label) ->
                    FilterChip(
                        selected = selectedState == state,
                        onClick = { selectedState = state },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Describe the footpath or kerb condition") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            RaastaCard {
                Text("Location Tag", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(locationSourceNote, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                RaastaSecondaryButton(
                    text = "Use Current GPS Location",
                    icon = Icons.Rounded.MyLocation,
                    onClick = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
            }

            RaastaCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Submit for Public Moderation", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Private observations stay local only. Public submissions require server moderation before appearing to others.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isPublicSubmission, onCheckedChange = { isPublicSubmission = it })
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Consent to Image Upload", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Images are never uploaded automatically without explicit consent.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = imageUploadConsented, onCheckedChange = { imageUploadConsented = it })
                }
            }

            RaastaPrimaryButton(
                text = "Save Observation Locally",
                icon = Icons.Rounded.Save,
                enabled = description.isNotBlank(),
                onClick = {
                    onSubmitReport(
                        selectedType,
                        selectedState,
                        description,
                        latitude,
                        longitude,
                        imageUploadConsented,
                        isPublicSubmission
                    )
                }
            )
        }
    }
}
