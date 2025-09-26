package com.sixflags.kmp.core.utils

actual class UUID {
    actual companion object {
        actual fun randomUUIDAsString(): String {
            return java.util.UUID.randomUUID().toString()
        }
    }
}
