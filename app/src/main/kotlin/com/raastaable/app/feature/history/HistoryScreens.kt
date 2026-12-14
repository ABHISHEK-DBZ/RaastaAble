package com.raastaable.app.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raastaable.core.designsystem.components.AccessibilityStatusBadge
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.Observation
import com.raastaable.core.domain.model.SyncQueueSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationHistoryScreen(
    observations: List<Observation>,
    onDeleteObservation: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Observation History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (observations.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(RaastaSpacing.lg),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No observations recorded yet.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Reports you log offline or via the AI scanner appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(RaastaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(observations, key = { it.id }) { obs ->
                    RaastaCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = obs.barrierType.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = { onDeleteObservation(obs.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete observation")
                            }
                        }
                        AccessibilityStatusBadge(state = obs.accessibilityState)
                        Spacer(Modifier.height(6.dp))
                        Text(obs.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Sync: ${obs.syncStatus.name} • Visibility: ${if (obs.isPublicSubmission) "Public Queue" else "Private Local"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    syncSummary: SyncQueueSummary,
    isFirebaseConfigured: Boolean,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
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
                Text("Sync Queue Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${syncSummary.pendingCount} pending, ${syncSummary.failedCount} retrying.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (!isFirebaseConfigured) {
                RaastaCard {
                    Text("Cloud Sync Inactive", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Add app/google-services.json to enable Firebase cloud sync and community report moderation.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
