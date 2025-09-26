package com.sixflags.kmp.core.utils

import platform.Foundation.NSUUID

actual class UUID {
    actual companion object {
        actual fun randomUUIDAsString(): String {
            return NSUUID().UUIDString()
        }
    }
}
