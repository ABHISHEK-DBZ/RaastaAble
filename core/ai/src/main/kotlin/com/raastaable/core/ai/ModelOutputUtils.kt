package com.raastaable.core.ai

import android.graphics.Bitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ImagePreprocessor {
    fun preprocessRgbNormalized(
        bitmap: Bitmap,
        targetWidth: Int,
        targetHeight: Int,
        quantizedUint8: Boolean
    ): ByteBuffer {
        val scaled = if (bitmap.width == targetWidth && bitmap.height == targetHeight) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        }

        val channels = 3
        val bytesPerChannel = if (quantizedUint8) 1 else 4
        val buffer = ByteBuffer.allocateDirect(targetWidth * targetHeight * channels * bytesPerChannel)
        buffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(targetWidth * targetHeight)
        scaled.getPixels(pixels, 0, targetWidth, 0, 0, targetWidth, targetHeight)

        for (pixel in pixels) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            if (quantizedUint8) {
                buffer.put(r.toByte())
                buffer.put(g.toByte())
                buffer.put(b.toByte())
            } else {
                buffer.putFloat(r / 255.0f)
                buffer.putFloat(g / 255.0f)
                buffer.putFloat(b / 255.0f)
            }
        }
        buffer.rewind()
        return buffer
    }
}

object DetectionOutputParser {
    fun parseDetections(
        boxes: Array<FloatArray>,
        classes: FloatArray,
        scores: FloatArray,
        labels: List<String>,
        modelVersion: String,
        timestampUtcMillis: Long,
        inferenceDurationMs: Long,
        confidenceThreshold: Float = 0.40f
    ): List<BarrierDetectionResult> {
        val count = minOf(boxes.size, classes.size, scores.size)
        val results = mutableListOf<BarrierDetectionResult>()
        for (i in 0 until count) {
            val score = scores[i]
            if (!score.isFinite() || score < confidenceThreshold) continue
            val classId = classes[i].toInt().coerceAtLeast(0)
            val label = labels.getOrElse(classId) { "unknown_$classId" }
            val box = boxes[i]
            if (box.size < 4) continue
            // SSD/TFLite convention: [ymin, xmin, ymax, xmax] normalized 0..1
            val top = box[0].coerceIn(0f, 1f)
            val left = box[1].coerceIn(0f, 1f)
            val bottom = box[2].coerceIn(0f, 1f)
            val right = box[3].coerceIn(0f, 1f)
            if (right <= left || bottom <= top) continue

            results += BarrierDetectionResult(
                classId = classId,
                className = label,
                confidence = score.coerceIn(0f, 1f),
                boundingBox = BoundingBox(left = left, top = top, right = right, bottom = bottom),
                timestampUtcMillis = timestampUtcMillis,
                modelVersion = modelVersion,
                inferenceDurationMs = inferenceDurationMs,
                uncertainty = (1.0f - score.coerceIn(0f, 1f))
            )
        }
        return results.sortedByDescending { it.confidence }
    }
}
