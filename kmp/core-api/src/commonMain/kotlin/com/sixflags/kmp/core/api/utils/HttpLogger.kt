package com.sixflags.kmp.core.api.utils

import io.ktor.client.plugins.logging.Logger

object HttpLogger : Logger {
    override fun log(message: String) {
        println(message)
    }
}
