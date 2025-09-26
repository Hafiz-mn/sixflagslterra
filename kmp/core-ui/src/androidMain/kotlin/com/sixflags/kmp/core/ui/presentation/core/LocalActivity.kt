package com.sixflags.kmp.core.ui.presentation.core

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.fragment.app.FragmentActivity

@Suppress("ktlint:standard:max-line-length", "detekt:MaxLineLength")
val LocalActivity = staticCompositionLocalOf<FragmentActivity> {
    error("CompositionLocal LocalActivity not present. Ensure to provide a `LocalActivity` via `CompositionLocalProvider` at the root level composable.")
}
