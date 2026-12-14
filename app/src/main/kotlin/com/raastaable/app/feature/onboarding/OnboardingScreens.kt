package com.raastaable.app.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AccessibleForward
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.raastaable.core.designsystem.components.AccessibilityStatusBadge
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.components.RaastaSecondaryButton
import com.raastaable.core.designsystem.theme.RaastaSpacing
import com.raastaable.core.domain.model.AccessibilityState
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(650)
        onFinished()
    }
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Subtle Indian urban skyline / India Gate silhouette at bottom
            val skylineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val w = size.width
                val h = size.height
                drawRect(skylineColor, topLeft = Offset(0f, h * 0.72f), size = Size(w * 0.14f, h * 0.28f))
                drawRect(skylineColor, topLeft = Offset(w * 0.16f, h * 0.55f), size = Size(w * 0.12f, h * 0.45f))
                // Central arch silhouette
                drawRect(skylineColor, topLeft = Offset(w * 0.38f, h * 0.35f), size = Size(w * 0.24f, h * 0.65f))
                drawRect(Color.White.copy(alpha = 0.7f), topLeft = Offset(w * 0.45f, h * 0.58f), size = Size(w * 0.10f, h * 0.42f))
                drawRect(skylineColor, topLeft = Offset(w * 0.66f, h * 0.58f), size = Size(w * 0.14f, h * 0.42f))
                drawRect(skylineColor, topLeft = Offset(w * 0.83f, h * 0.68f), size = Size(w * 0.17f, h * 0.32f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(RaastaSpacing.lg),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.AccessibleForward,
                            contentDescription = "RaastaAble Logo",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "RaastaAble",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Accessible routes.\nAn inclusive India.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(120.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onContinue: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(RaastaSpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onContinue) {
                    Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (step) {
                                0 -> Icons.Rounded.Map
                                1 -> Icons.Rounded.CameraAlt
                                else -> Icons.Rounded.OfflineBolt
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(84.dp)
                        )
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = when (step) {
                        0 -> "Navigate without barriers"
                        1 -> "AI-assisted path detection"
                        else -> "Offline-first & honest status"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = when (step) {
                        0 -> "Find safe, ramp-equipped and wheelchair-friendly routes around you."
                        1 -> "Use CameraX and on-device LiteRT to spot stairs, broken surfaces, and blocked footpaths."
                        else -> "Reports save locally first. Unverified streets are clearly marked Unknown—never guessed as safe."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (step == 2) {
                    Spacer(Modifier.height(18.dp))
                    RaastaCard {
                        Text(
                            text = "Accessibility Status Key",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccessibilityState.entries.forEach { state ->
                                AccessibilityStatusBadge(state = state)
                            }
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == step) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == step) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
                RaastaPrimaryButton(
                    text = if (step < 2) "Next" else "Get Started",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = {
                        if (step < 2) step++ else onContinue()
                    }
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    isFirebaseConfigured: Boolean,
    onContinueAsGuest: () -> Unit,
    onSignIn: () -> Unit,
    onRegister: () -> Unit
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(RaastaSpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.AccessibleForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = "Welcome to RaastaAble",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Start immediately in Guest Mode with full local map, scanner, reporting, and route scoring—no account required.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isFirebaseConfigured) {
                    RaastaCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = "Local Offline Mode Active",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Firebase project config (google-services.json) is not added yet. Guest Mode is fully functional locally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RaastaPrimaryButton(
                    text = "Continue as Guest (Offline Ready)",
                    icon = Icons.Rounded.Person,
                    onClick = onContinueAsGuest
                )
                RaastaSecondaryButton(
                    text = "Sign In with Email",
                    onClick = onSignIn
                )
                RaastaSecondaryButton(
                    text = "Create Account",
                    onClick = onRegister
                )
            }
        }
    }
}
