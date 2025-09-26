package com.sixflags.kmp.core.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

class AndroidDatabaseDriverFactory(private val context: Context) : DatabaseDriverFactory {
    override fun create(): SqlDriver {
        return AndroidSqliteDriver(SixFlagsDb.Schema, context, "sixflags.db")
    }
}
