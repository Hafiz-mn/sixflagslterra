package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.utils.DateTimeProvider
import com.soywiz.klock.Date
import com.soywiz.klock.DateTime
import com.soywiz.klock.Time

class FakeDateTimeProvider(
    // A fake date/time used to validate in test cases
    var date: Date = Date(2023, 1, 6),
    var time: Time = Time(9, 30, 0, 0),
) : DateTimeProvider {

    override fun now(): DateTime {
        return DateTime(date, time)
    }

    override fun nowUtc(): DateTime {
        return DateTime(date, time)
    }
}
