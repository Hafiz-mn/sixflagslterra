package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter
import com.sixflags.kmp.core.utils.parseDateTime
import com.soywiz.klock.DateFormat.Companion.DEFAULT_FORMAT
import com.soywiz.klock.DateFormat.Companion.FORMAT_DATE
import com.soywiz.klock.DateTimeRange

object DateTimeRangeColumnAdapter : ColumnAdapter<DateTimeRange, String> {
    override fun decode(databaseValue: String): DateTimeRange {
        val (start, end) = databaseValue.split(TIMESTAMP_DIVIDER)
        return try {
            DateTimeRange(
                from = start.parseDateTime(DEFAULT_FORMAT),
                to = end.parseDateTime(DEFAULT_FORMAT),
            )
        } catch (e: Exception) {
            DateTimeRange(
                from = start.parseDateTime(FORMAT_DATE),
                to = end.parseDateTime(FORMAT_DATE),
            )
        }
    }

    override fun encode(value: DateTimeRange): String {
        return try {
            StringBuilder().apply {
                append(value.from.format(DEFAULT_FORMAT))
                append(TIMESTAMP_DIVIDER)
                append(value.to.format(DEFAULT_FORMAT))
            }.toString()
        } catch (e: Exception) {
            StringBuilder().apply {
                append(value.from.format(FORMAT_DATE))
                append(TIMESTAMP_DIVIDER)
                append(value.to.format(FORMAT_DATE))
            }.toString()
        }
    }
}

private const val TIMESTAMP_DIVIDER = "//"
