package com.raastaable.core.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class GeohashUtilTest {
    @Test
    fun `encode produces deterministic 7 char geohash for New Delhi coordinates`() {
        val hash = GeohashUtil.encode(28.6139, 77.2090, precision = 7)
        assertThat(hash).hasLength(7)
        assertThat(hash).startsWith("ttnf")
    }
}
