package com.raastaable.core.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.raastaable.core.common.ClockProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiteRtBarrierDetectionEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: ClockProvider
) : BarrierDetectionEngine {

    private val mutex = Mutex()
    private var interpreter: Interpreter? = null
    private var runtimeState: ModelRuntimeState = ModelRuntimeState.Uninitialized
    private var labels: List<String> = DEFAULT_LABELS
    private var modelChecksum: String = "NOT_INSTALLED"
    private var modelVersion: String = "uninstalled"
    private var inputWidth = 320
    private var inputHeight = 320
    private var isQuantizedInput = true

    override suspend fun initialize(): ModelRuntimeState = mutex.withLock {
        if (runtimeState is ModelRuntimeState.Ready) return@withLock runtimeState

        return@withLock withContext(Dispatchers.IO) {
            labels = loadLabelsOrDefault()
            val assetList = context.assets.list("ml")?.toSet().orEmpty()
            if (!assetList.contains(MODEL_FILE_NAME)) {
                runtimeState = ModelRuntimeState.ModelNotInstalled(
                    expectedAssetPath = MODEL_ASSET_PATH,
                    reason = "No trained LiteRT model file ($MODEL_ASSET_PATH) is bundled yet. Use manual reporting or export a trained model via ml/scripts/export_litert.py."
                )
                return@withContext runtimeState
            }

            try {
                val (buffer, sha256) = loadMappedAssetWithSha256(MODEL_ASSET_PATH)
                modelChecksum = sha256
                modelVersion = "1.0.0-litert"

                val options = Interpreter.Options().apply {
                    setNumThreads(4)
                }
                val interp = Interpreter(buffer, options)
                val inputTensor = interp.getInputTensor(0)
                val shape = inputTensor.shape() // Expected [1, H, W, 3]
                if (shape.size != 4 || shape[3] != 3) {
                    interp.close()
                    runtimeState = ModelRuntimeState.Error(
                        "Invalid model input tensor shape: ${shape.contentToString()}; expected [1, H, W, 3]."
                    )
                    return@withContext runtimeState
                }
                if (interp.outputTensorCount < 1) {
                    interp.close()
                    runtimeState = ModelRuntimeState.Error(
                        "Invalid model output tensor count: ${interp.outputTensorCount}; expected >= 1."
                    )
                    return@withContext runtimeState
                }

                inputHeight = shape[1]
                inputWidth = shape[2]
                isQuantizedInput = inputTensor.dataType() == DataType.UINT8

                interpreter = interp
                runtimeState = ModelRuntimeState.Ready(
                    modelVersion = modelVersion,
                    delegateUsed = "CPU (XNNPACK)",
                    sha256Checksum = modelChecksum,
                    inputShape = shape,
                    labels = labels
                )
                runtimeState
            } catch (t: Throwable) {
                runtimeState = ModelRuntimeState.Error(
                    message = "Failed to initialize LiteRT model: ${t.message}",
                    cause = t
                )
                runtimeState
            }
        }
    }

    override suspend fun detect(bitmap: Bitmap): DetectionOutcome = mutex.withLock {
        val currentState = runtimeState
        val interp = interpreter
        if (currentState !is ModelRuntimeState.Ready || interp == null) {
            val reason = when (currentState) {
                is ModelRuntimeState.ModelNotInstalled -> currentState.reason
                is ModelRuntimeState.Error -> currentState.message
                else -> "Detection model is not initialized."
            }
            return@withLock DetectionOutcome.ModelUnavailable(reason)
        }

        return@withLock withContext(Dispatchers.Default) {
            try {
                val startMs = SystemClock.elapsedRealtime()
                val inputBuffer = ImagePreprocessor.preprocessRgbNormalized(
                    bitmap = bitmap,
                    targetWidth = inputWidth,
                    targetHeight = inputHeight,
                    quantizedUint8 = isQuantizedInput
                )

                val results = if (interp.outputTensorCount >= 3) {
                    val maxDetections = interp.getOutputTensor(0).shape().getOrElse(1) { 10 }
                    val boxes = Array(1) { Array(maxDetections) { FloatArray(4) } }
                    val classes = Array(1) { FloatArray(maxDetections) }
                    val scores = Array(1) { FloatArray(maxDetections) }
                    val numDetections = FloatArray(1)

                    val outputs = mutableMapOf<Int, Any>(
                        0 to boxes,
                        1 to classes,
                        2 to scores
                    )
                    if (interp.outputTensorCount >= 4) {
                        outputs[3] = numDetections
                    }

                    interp.runForMultipleInputsOutputs(arrayOf(inputBuffer), outputs)
                    val durationMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    DetectionOutputParser.parseDetections(
                        boxes = boxes[0],
                        classes = classes[0],
                        scores = scores[0],
                        labels = labels,
                        modelVersion = modelVersion,
                        timestampUtcMillis = clock.nowUtcMillis(),
                        inferenceDurationMs = durationMs
                    )
                } else {
                    // Single-tensor MobileNetV3 classification output: [1, numClasses]
                    val numClasses = interp.getOutputTensor(0).shape().getOrElse(1) { labels.size }
                    val probs = Array(1) { FloatArray(numClasses) }
                    interp.run(inputBuffer, probs)
                    val durationMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    val row = probs[0]
                    val bestIdx = row.indices.maxByOrNull { row[it] } ?: 0
                    val bestScore = row.getOrElse(bestIdx) { 0f }.coerceIn(0f, 1f)
                    val bestLabel = labels.getOrElse(bestIdx) { "other" }
                    if (bestScore >= 0.40f) {
                        listOf(
                            BarrierDetectionResult(
                                classId = bestIdx,
                                className = bestLabel,
                                confidence = bestScore,
                                boundingBox = BoundingBox(0.05f, 0.05f, 0.95f, 0.95f),
                                timestampUtcMillis = clock.nowUtcMillis(),
                                modelVersion = modelVersion,
                                inferenceDurationMs = durationMs,
                                uncertainty = 1.0f - bestScore
                            )
                        )
                    } else {
                        emptyList()
                    }
                }
                val durationMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)

                DetectionOutcome.Success(
                    detections = results,
                    inferenceDurationMs = durationMs,
                    modelVersion = modelVersion,
                    delegateUsed = currentState.delegateUsed
                )
            } catch (t: Throwable) {
                DetectionOutcome.Failure("Inference failed: ${t.message}")
            }
        }
    }

    override fun getModelInfo(): ModelInfoSnapshot = ModelInfoSnapshot(
        state = runtimeState,
        modelFileName = MODEL_FILE_NAME,
        version = modelVersion,
        sha256Checksum = modelChecksum,
        labels = labels,
        supportsCpuFallback = true
    )

    override fun close() {
        interpreter?.close()
        interpreter = null
        runtimeState = ModelRuntimeState.Uninitialized
    }

    private fun loadLabelsOrDefault(): List<String> {
        return try {
            context.assets.open(LABELS_ASSET_PATH).bufferedReader().useLines { lines ->
                lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
            }.ifEmpty { DEFAULT_LABELS }
        } catch (_: Throwable) {
            DEFAULT_LABELS
        }
    }

    private fun loadMappedAssetWithSha256(assetPath: String): Pair<MappedByteBuffer, String> {
        val afd = context.assets.openFd(assetPath)
        FileInputStream(afd.fileDescriptor).use { fis ->
            val channel = fis.channel
            val mapped = channel.map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.length)
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = ByteArray(8192)
            context.assets.open(assetPath).use { stream ->
                var read = stream.read(bytes)
                while (read != -1) {
                    digest.update(bytes, 0, read)
                    read = stream.read(bytes)
                }
            }
            val hex = digest.digest().joinToString("") { "%02x".format(it) }
            return mapped to hex
        }
    }

    companion object {
        const val MODEL_FILE_NAME = "raastaable_barriers.tflite"
        const val MODEL_ASSET_PATH = "ml/$MODEL_FILE_NAME"
        const val LABELS_ASSET_PATH = "ml/labels.txt"
        val DEFAULT_LABELS = listOf(
            "blocked_footpath",
            "broken_surface",
            "stairs_or_high_kerb",
            "missing_or_unusable_ramp",
            "construction_obstruction"
        )
    }
}
