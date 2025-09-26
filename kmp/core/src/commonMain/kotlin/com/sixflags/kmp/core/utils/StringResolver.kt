package com.sixflags.kmp.core.utils

interface StringResolver {
    fun resolve(id: String): String
    fun resolve(id: String, args: Array<Any>): String
}
