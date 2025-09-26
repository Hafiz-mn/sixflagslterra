package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import com.sixflags.android.core.ui.core.UiConstants.ONE

// Fill any empty space below list with white background
@Composable
fun ColumnScope.Filler(color: Color = White) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(ONE)
            .background(color),
    )
}
