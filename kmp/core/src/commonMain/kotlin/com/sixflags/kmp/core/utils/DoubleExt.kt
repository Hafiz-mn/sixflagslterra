package com.sixflags.kmp.core.utils

import kotlin.math.round
import kotlin.math.roundToInt

fun Double.metersToMiles(): Int {
    return (this * MILES_IN_METER).roundToInt()
}

fun Double.metersToKilometers(): Int {
    return (this / 1000.0).roundToInt()
}

fun Double.round(decimals: Int): Double {
    var multiplier = 1.0
    repeat(decimals) { multiplier *= 10 }
    return round(this * multiplier) / multiplier
}

fun Long.centsToDollars(): Double {
    return (this.toDouble() / 100.0).round(2)
}

const val MILES_IN_METER = 0.0006213712
