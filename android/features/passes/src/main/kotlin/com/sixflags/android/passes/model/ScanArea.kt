package com.sixflags.android.passes.model

import android.util.Size
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset

/**
 * Represents the measurement of the scan area on the screen
 */
@Immutable
data class ScanArea(
    val offset: Offset,
    val size: Size,
) {
    companion object {
        val Default = ScanArea(
            offset = Offset.Zero,
            size = Size(0, 0),
        )
    }
}
