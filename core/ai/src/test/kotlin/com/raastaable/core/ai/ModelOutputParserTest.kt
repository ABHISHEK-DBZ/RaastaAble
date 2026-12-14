package com.raastaable.core.ai

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ModelOutputParserTest {
    @Test
    fun `parseDetections filters below threshold and computes uncertainty`() {
        val boxes = arrayOf(
            floatArrayOf(0.1f, 0.2f, 0.5f, 0.6f),
            floatArrayOf(0.2f, 0.3f, 0.7f, 0.8f)
        )
        val classes = floatArrayOf(0f, 2f)
        val scores = floatArrayOf(0.82f, 0.25f)
        val labels = LiteRtBarrierDetectionEngine.DEFAULT_LABELS

        val results = DetectionOutputParser.parseDetections(
            boxes = boxes,
            classes = classes,
            scores = scores,
            labels = labels,
            modelVersion = "1.0.0-test",
            timestampUtcMillis = 1_765_000_000_000L,
            inferenceDurationMs = 28L,
            confidenceThreshold = 0.40f
        )

        assertThat(results).hasSize(1)
        val first = results.first()
        assertThat(first.className).isEqualTo("blocked_footpath")
        assertThat(first.confidence).isWithin(0.001f).of(0.82f)
        assertThat(first.uncertainty).isWithin(0.001f).of(0.18f)
    }
}
