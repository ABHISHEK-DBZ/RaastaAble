package com.raastaable.core.ai

import android.graphics.Bitmap

data class BoundingBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class BarrierDetectionResult(
    val classId: Int,
    val className: String,
    val confidence: Float,
    val boundingBox: BoundingBox,
    val timestampUtcMillis: Long,
    val modelVersion: String,
    val inferenceDurationMs: Long,
    val uncertainty: Float
)

sealed interface ModelRuntimeState {
    data object Uninitialized : ModelRuntimeState
    data class Ready(
        val modelVersion: String,
        val delegateUsed: String,
        val sha256Checksum: String,
        val inputShape: IntArray,
        val labels: List<String>
    ) : ModelRuntimeState
    data class ModelNotInstalled(val expectedAssetPath: String, val reason: String) : ModelRuntimeState
    data class Error(val message: String, val cause: Throwable? = null) : ModelRuntimeState
}

sealed interface DetectionOutcome {
    data class Success(
        val detections: List<BarrierDetectionResult>,
        val inferenceDurationMs: Long,
        val modelVersion: String,
        val delegateUsed: String
    ) : DetectionOutcome

    data class ModelUnavailable(val reason: String) : DetectionOutcome
    data class Failure(val error: String) : DetectionOutcome
}

data class ModelInfoSnapshot(
    val state: ModelRuntimeState,
    val modelFileName: String,
    val version: String,
    val sha256Checksum: String,
    val labels: List<String>,
    val supportsCpuFallback: Boolean = true
)

interface BarrierDetectionEngine {
    suspend fun initialize(): ModelRuntimeState
    suspend fun detect(bitmap: Bitmap): DetectionOutcome
    fun getModelInfo(): ModelInfoSnapshot
    fun close()
}
