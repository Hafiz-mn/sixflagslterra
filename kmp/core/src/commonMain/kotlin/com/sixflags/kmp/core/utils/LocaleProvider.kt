package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_AM_PM_TIME
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_DATE
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_DATE_FRENCH
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_DATE_US
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_LONG_DATE_EXPIRY
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_NAMED_MONTH_AND_DAY
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_NAMED_MONTH_DAY_AND_TIME
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_NAMED_MONTH_DAY_AND_TIME_AM_PM
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_NAMED_MONTH_DAY_YEAR
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_TIME
import com.sixflags.kmp.core.utils.Language.ENGLISH
import com.sixflags.kmp.core.utils.Language.ENGLISH_US
import com.sixflags.kmp.core.utils.Language.FRENCH
import com.sixflags.kmp.core.utils.Language.SPANISH
import com.soywiz.klock.DateFormat
import com.soywiz.klock.KlockLocale
import com.soywiz.klock.locale.french
import com.soywiz.klock.locale.spanish

interface LocaleProvider {

    fun getLocaleCode(): String

    fun getDisplayTimeFormat(): DateFormat {
        return when (getLocaleCode().lowercase()) {
            ENGLISH, ENGLISH_US -> DISPLAY_AM_PM_TIME
            else -> DISPLAY_TIME
        }.let(::getLocaleDateFormat)
    }

    fun getDisplayDateFormat(): DateFormat {
        return when (getLocaleCode().lowercase()) {
            ENGLISH, ENGLISH_US -> DISPLAY_DATE_US
            FRENCH -> DISPLAY_DATE_FRENCH
            else -> DISPLAY_DATE
        }.let(::getLocaleDateFormat)
    }

    fun getDisplayDateForCouponExpiry(): DateFormat {
        val localeCode = getLocaleCode().lowercase()
        return when {
            localeCode.contains(ENGLISH_US) -> DISPLAY_DATE_US
            localeCode.contains(FRENCH) -> DISPLAY_DATE_FRENCH
            else -> DISPLAY_LONG_DATE_EXPIRY
        }.let(::getLocaleDateFormat)
    }

    fun getDisplayNamedMonthDayAndTimeFormat(): DateFormat {
        return when (getLocaleCode().lowercase()) {
            ENGLISH, ENGLISH_US -> DISPLAY_NAMED_MONTH_DAY_AND_TIME_AM_PM
            else -> DISPLAY_NAMED_MONTH_DAY_AND_TIME
        }.let(::getLocaleDateFormat)
    }

    fun getDisplayNamedMonthAndDayFormat(): DateFormat {
        return getLocaleDateFormat(DISPLAY_NAMED_MONTH_AND_DAY)
    }

    fun getDisplayNamedMonthDayYearFormat(): DateFormat {
        return getLocaleDateFormat(DISPLAY_NAMED_MONTH_DAY_YEAR)
    }

    fun getLocaleDateFormat(pattern: String): DateFormat {
        return DateFormat(pattern).withLocale(getKlockLocale())
    }

    fun getKlockLocale(): KlockLocale {
        val locale = getLocaleCode()

        return when {
            locale.startsWith(FRENCH) -> KlockLocale.french
            locale.startsWith(SPANISH) -> KlockLocale.spanish
            else -> KlockLocale.english
        }
    }

    fun getDeviceLanguage(): DeviceLanguage {
        val localeCode = getLocaleCode().lowercase()
        return when {
            localeCode.startsWith(DeviceLanguage.FRENCH.languageCode) -> DeviceLanguage.FRENCH
            localeCode.startsWith(DeviceLanguage.SPANISH.languageCode) -> DeviceLanguage.SPANISH
            else -> DeviceLanguage.ENGLISH
        }
    }
}

private object Language {
    const val ENGLISH_US = "en-us"
    const val ENGLISH = "en"
    const val FRENCH = "fr"
    const val SPANISH = "es"
}

enum class DeviceLanguage(val languageCode: String) {
    ENGLISH("en"),
    FRENCH("fr"),
    SPANISH("es"),
}
