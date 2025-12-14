package com.superkent.familydrugcabinet.util

import platform.Foundation.NSUUID
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

actual object PlatformUtils {
    actual fun generateUUID(): String {
        return NSUUID.UUID().UUIDString
    }

    // Helper to convert NSDate to Kotlin LocalDateTime for iOS consumption
    fun nsDateToKotlinLocalDateTime(date: NSDate): LocalDateTime {
        val instant = Instant.fromEpochSeconds(date.timeIntervalSince1970.toLong())
        return instant.toLocalDateTime(TimeZone.currentSystemDefault())
    }
}
