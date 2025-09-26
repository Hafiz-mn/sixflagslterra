package com.sixflags.android.core.ui.extensions

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

val StatusBarHeight: Dp
    @Composable
    get() = WindowInsets.statusBars.getTop(LocalDensity.current).toDp()

val NavigationBarHeight: Dp
    @Composable
    get() = WindowInsets.navigationBars.getBottom(LocalDensity.current).toDp()
