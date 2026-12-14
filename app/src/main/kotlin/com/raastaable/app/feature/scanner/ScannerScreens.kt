package com.raastaable.app.feature.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.raastaable.app.ui.viewmodel.ScannerUiState
import com.raastaable.core.ai.DetectionOutcome
import com.raastaable.core.ai.LiteRtBarrierDetectionEngine
import com.raastaable.core.ai.ModelRuntimeState
import com.raastaable.core.designsystem.components.RaastaCard
import com.raastaable.core.designsystem.components.RaastaPrimaryButton
import com.raastaable.core.designsystem.components.RaastaSecondaryButton
import com.raastaable.core.designsystem.components.RaastaStatusBanner
import com.raastaable.core.designsystem.theme.RaastaSpacing
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScannerScreen(
    uiState: ScannerUiState,
    onFilterSelected: (String?) -> Unit,
    onAnalyzeBitmap: (Bitmap) -> Unit,
    onManualReportFallback: () -> Unit,
    onOpenModelInfo: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Barrier Scanner") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenModelInfo) {
                        Icon(Icons.Rounded.Info, contentDescription = "Model Information")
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
            // Quick filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = RaastaSpacing.md, vertical = RaastaSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.activeFilterLabel == null,
                    onClick = { onFilterSelected(null) },
                    label = { Text("All Classes") }
                )
                LiteRtBarrierDetectionEngine.DEFAULT_LABELS.forEach { label ->
                    FilterChip(
                        selected = uiState.activeFilterLabel == label,
                        onClick = { onFilterSelected(label) },
                        label = { Text(label.replace('_', ' ')) }
                    )
                }
            }

            if (uiState.modelState is ModelRuntimeState.ModelNotInstalled) {
                RaastaStatusBanner(
                    title = "Detection Model Not Installed",
                    subtitle = "No .tflite barrier model is bundled yet. You can still preview & log barriers manually.",
                    icon = Icons.Rounded.Info,
                    tint = MaterialTheme.colorScheme.secondary,
                    background = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    actionLabel = "Details",
                    onAction = onOpenModelInfo,
                    modifier = Modifier.padding(horizontal = RaastaSpacing.md)
                )
                Spacer(Modifier.height(8.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = RaastaSpacing.md)
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener({
                                try {
                                    val provider = future.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        imageCapture
                                    )
                                } catch (t: Throwable) {
                                    cameraError = "Camera unavailable: ${t.message}"
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RaastaCard(modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            text = "Camera permission is required to scan footpath barriers.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        RaastaPrimaryButton(
                            text = "Grant Camera Permission",
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                        )
                    }
                }

                if (cameraError != null) {
                    RaastaCard(modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)) {
                        Text(cameraError!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(RaastaSpacing.md),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasCameraPermission) {
                    RaastaPrimaryButton(
                        text = if (uiState.isAnalyzing) "Analyzing..." else "Capture & Analyze Frame",
                        icon = Icons.Rounded.CameraAlt,
                        enabled = !uiState.isAnalyzing,
                        onClick = {
                            imageCapture.takePicture(
                                executor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = image.toBitmap()
                                        image.close()
                                        onAnalyzeBitmap(bmp)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        cameraError = exception.message
                                    }
                                }
                            )
                        }
                    )
                }
                RaastaSecondaryButton(
                    text = "Manual Barrier Report Fallback",
                    icon = Icons.Rounded.AddLocationAlt,
                    onClick = onManualReportFallback
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectionResultsScreen(
    uiState: ScannerUiState,
    onCreateReportFromDetection: (String, Float) -> Unit,
    onManualReportFallback: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detection Results") },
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
            when (val outcome = uiState.lastOutcome) {
                is DetectionOutcome.ModelUnavailable -> {
                    RaastaCard {
                        Text(
                            text = "Model Not Available",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = outcome.reason,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        RaastaPrimaryButton(
                            text = "Log Barrier Manually",
                            onClick = onManualReportFallback
                        )
                    }
                }
                is DetectionOutcome.Success -> {
                    if (outcome.detections.isEmpty()) {
                        RaastaCard {
                            Text("No barriers above confidence threshold were detected in this frame.")
                        }
                    } else {
                        outcome.detections.forEach { det ->
                            RaastaCard {
                                Text(
                                    text = det.className.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Confidence: ${(det.confidence * 100).toInt()}% • Uncertainty: ${(det.uncertainty * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Model: ${det.modelVersion} • Inference: ${det.inferenceDurationMs} ms",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                RaastaPrimaryButton(
                                    text = "Confirm & Save Report",
                                    onClick = { onCreateReportFromDetection(det.className, det.confidence) }
                                )
                            }
                        }
                    }
                }
                is DetectionOutcome.Failure -> {
                    RaastaCard {
                        Text("Inference Error: ${outcome.error}", color = MaterialTheme.colorScheme.error)
                    }
                }
                null -> {
                    RaastaCard {
                        Text("No frame analyzed yet. Open the Camera Scanner to capture a street scene.")
                    }
                }
            }
        }
    }
}
