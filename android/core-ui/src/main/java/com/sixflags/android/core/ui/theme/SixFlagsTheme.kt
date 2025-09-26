package com.sixflags.android.core.ui.theme

import android.annotation.SuppressLint
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Shapes
import androidx.compose.material.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun SixFlagsTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val uiController = rememberSystemUiController()
    val colors = if (isDarkTheme) SixFlagsDarkPalette else SixFlagsLightPalette

    SideEffect {
        uiController.run {
            setSystemBarsColor(
                color = Transparent,
                darkIcons = false,
            )
            setNavigationBarColor(
                color = Transparent,
                darkIcons = false,
            )
        }
    }

    MaterialTheme(
        colors = colors,
        typography = SixFlagsTypography,
        shapes = SixFlagsShapes,
        content = content,
    )
}

@SuppressLint("ComposableNaming")
@Composable
fun setStatusBarColors(color: Color = Transparent, isDarkIcons: Boolean) {
    val uiController = rememberSystemUiController()
    SideEffect {
        uiController.setStatusBarColor(
            color = color,
            darkIcons = isDarkIcons,
        )
    }
}

@Composable
fun setNavigationBarColors(isDarkIcons: Boolean, backgroundColor: Color) {
    val uiController = rememberSystemUiController()
    SideEffect {
        uiController.setNavigationBarColor(
            color = backgroundColor,
            darkIcons = isDarkIcons,
        )
    }
}

object SixFlagsTheme {

    val colors: Colors
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colors

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = SixFlagsTypography

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = SixFlagsShapes
}
