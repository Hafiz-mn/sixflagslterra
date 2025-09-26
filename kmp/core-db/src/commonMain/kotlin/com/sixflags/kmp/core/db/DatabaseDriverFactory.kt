package com.sixflags.kmp.core.db

import app.cash.sqldelight.db.SqlDriver

interface DatabaseDriverFactory {

    fun create(): SqlDriver
}
