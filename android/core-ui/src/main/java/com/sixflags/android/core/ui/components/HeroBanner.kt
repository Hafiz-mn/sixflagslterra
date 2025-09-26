package com.sixflags.android.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.modifiers.shimmerBackground

@Composable
fun HeroBanner(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    bannerImageUrl: String,
) {
    RemoteImage(
        modifier = modifier.fillMaxWidth()
            .let { if (isLoading) it.shimmerBackground() else it },
        imageUrl = bannerImageUrl,
        fallbackResId = 0,
    )
}
