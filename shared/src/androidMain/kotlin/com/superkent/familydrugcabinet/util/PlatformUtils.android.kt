package com.superkent.familydrugcabinet.util

import java.util.UUID

actual object PlatformUtils {
    actual fun generateUUID(): String {
        return UUID.randomUUID().toString()
    }
}
