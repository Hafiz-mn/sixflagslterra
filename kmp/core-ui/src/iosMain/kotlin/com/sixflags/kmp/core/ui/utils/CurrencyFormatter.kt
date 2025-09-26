package com.sixflags.kmp.core.ui.utils

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

actual object CurrencyFormatter {

    actual fun format(amount: Double): String {
        return with(NSNumberFormatter()) {
            setCurrencySymbol("$")
            setLocale(NSLocale("en_US"))
            setNumberStyle(NSNumberFormatterCurrencyStyle)
            stringFromNumber(NSNumber(amount)) ?: ""
        }
    }
}
