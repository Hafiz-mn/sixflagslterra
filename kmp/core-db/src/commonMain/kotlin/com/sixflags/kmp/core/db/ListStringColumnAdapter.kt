@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter

object StringListAdapter : ColumnAdapter<List<String>, String> {
    override fun decode(databaseValue: String): List<String> {
        return if (databaseValue.isEmpty()) {
            emptyList()
        } else {
            databaseValue.split(",")
        }
    }

    override fun encode(value: List<String>): String {
        return value.joinToString(",")
    }
}
