package com.sixflags.kmp.core.utils

import com.soywiz.klock.DateTime
import com.soywiz.klock.DateTimeTz

interface DateTimeProvider {

    fun now(): DateTime

    fun nowUtc(): DateTime
}

internal class DefaultDateTimeProvider : DateTimeProvider {

    override fun now(): DateTime {
        // Given that the API deals everything in local time, we need to ensure we take the users
        // current time as a local time. Executing DateTime.now() will return the date time now
        // at UTC, which is no good. We need to know the local date time of that user.
        return DateTimeTz.nowLocal().local
    }

    override fun nowUtc(): DateTime {
        val now = DateTimeTz.nowLocal().utc
        return now
    }
}
