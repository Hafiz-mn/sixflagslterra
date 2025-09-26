package com.sixflags.kmp.core.utils

object DateTimeUtils {

    const val DISPLAY_AM_PM_TIME = "h:mma"
    const val DISPLAY_TIME = "HH:mm"
    const val DISPLAY_DATE_US = "MM/dd/yyyy"
    const val DISPLAY_DATE_FRENCH = "yyyy/MM/dd"
    const val DISPLAY_DATE = "dd/MM/yyyy"
    const val DISPLAY_LONG_DATE = "MMMM dd, yyyy"
    const val DISPLAY_LONG_DATE_EXPIRY = "MMM dd, yyyy"
    const val API_DATE_TIME = "yyyy-MM-ddTHH:mm:ss"
    const val API_DATE_TIME_WITH_MILLIS = "yyyy-MM-ddTHH:mm:ss.S"

    const val DISPLAY_DAY = "dd"
    const val DISPLAY_NAMED_MONTH_AND_DAY = "MMM dd"
    const val DISPLAY_NAMED_MONTH_DAY_YEAR = "MMM dd yyyy"
    const val DISPLAY_NAMED_MONTH_DAY_AND_TIME_AM_PM = "MMM dd h:mm a"
    const val DISPLAY_NAMED_MONTH_DAY_AND_TIME = "MMM dd HH:mm"

    fun convertSecondsToHours(seconds: Int): Int {
        return seconds / 60 / 60
    }
}

expect fun mapDateTimeStringWithOffset(dateTime: String, tz: String): String?

expect fun mapTimezoneIdToTimezoneShortName(timezoneId: String): String

expect fun mapTimezoneIdToHours(timezoneId: String): Int
