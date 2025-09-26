@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter

object IntListAdapter : ColumnAdapter<List<Int>, String> {
    override fun decode(databaseValue: String): List<Int> {
        return if (databaseValue.isEmpty()) {
            emptyList()
        } else {
            databaseValue.split(",").map { it.toInt() }
        }
    }

    override fun encode(value: List<Int>): String {
        return value.joinToString(",") { it.toString() }
    }
}
