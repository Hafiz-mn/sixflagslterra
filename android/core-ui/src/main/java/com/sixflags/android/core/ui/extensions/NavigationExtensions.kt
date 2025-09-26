package com.sixflags.android.core.ui.extensions

import android.os.Bundle
import androidx.navigation.NavBackStackEntry

fun NavBackStackEntry.requireArguments(): Bundle = this.arguments!!

inline fun <reified T> NavBackStackEntry.argument(key: String): T {
    return requireArguments().get(key) as T
}
