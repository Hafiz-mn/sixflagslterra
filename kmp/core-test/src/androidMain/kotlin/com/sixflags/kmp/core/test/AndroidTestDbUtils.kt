package com.sixflags.kmp.core.test

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.sixflags.kmp.core.db.SixFlagsDb

actual fun testDbConnection(): SqlDriver {
    return JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        .also { SixFlagsDb.Schema.create(it) }
}
