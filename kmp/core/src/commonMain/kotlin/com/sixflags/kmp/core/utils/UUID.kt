package com.sixflags.kmp.core.utils

expect class UUID {
    companion object {
        fun randomUUIDAsString(): String
    }
}
