package com.sixflags.kmp.core.test

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.sixflags.kmp.core.db.SixFlagsDb

actual fun testDbConnection(): SqlDriver {
    val schema = SixFlagsDb.Schema
    return NativeSqliteDriver(schema, "sixflags.db")
}
