package com.raastaable.core.common

import java.util.UUID

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : AppResult<Nothing>
}

object IdGenerator {
    fun newUuid(): String = UUID.randomUUID().toString()
}

interface ClockProvider {
    fun nowUtcMillis(): Long
}

class SystemClockProvider : ClockProvider {
    override fun nowUtcMillis(): Long = System.currentTimeMillis()
}

object GeohashUtil {
    private const val BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"

    fun encode(latitude: Double, longitude: Double, precision: Int = 7): String {
        var latMin = -90.0
        var latMax = 90.0
        var lonMin = -180.0
        var lonMax = 180.0
        val result = StringBuilder()
        var isLon = true
        var bit = 0
        var ch = 0

        while (result.length < precision) {
            if (isLon) {
                val mid = (lonMin + lonMax) / 2.0
                if (longitude >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    lonMin = mid
                } else {
                    lonMax = mid
                }
            } else {
                val mid = (latMin + latMax) / 2.0
                if (latitude >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    latMin = mid
                } else {
                    latMax = mid
                }
            }
            isLon = !isLon
            if (bit < 4) {
                bit++
            } else {
                result.append(BASE32[ch])
                bit = 0
                ch = 0
            }
        }
        return result.toString()
    }
}
