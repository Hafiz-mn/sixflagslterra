package com.sixflags.kmp.core.ui.utils

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

actual object CurrencyFormatter {

    actual fun format(amount: Double): String {
        return with(NumberFormat.getCurrencyInstance()) {
            currency = Currency.getInstance(Locale.US)
            val formattedValue = format(amount)
            // On some devices the formatter is returning US$1.00 and others just $1.00
            if (formattedValue.startsWith("US")) formattedValue.drop(2) else formattedValue
        }
    }
}
