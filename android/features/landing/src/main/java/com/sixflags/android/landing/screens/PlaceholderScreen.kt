package com.sixflags.android.landing.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.theme.ColorPrimary

@Composable
fun PlaceholderScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorPrimary)
            .scrollable(rememberScrollState(), orientation = Orientation.Vertical),
    )
}

@Preview
@Composable
private fun PlaceholderScreen_Preview() {
    PlaceholderScreen()
}
