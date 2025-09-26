package com.sixflags.android.features.dining.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.core.UiConstants.RESTAURANT_IMAGE_ASPECT_RATIO
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.modifiers.shimmerBackground

@Composable
internal fun HeroImage(
    inProgress: Boolean,
    imageUrl: String,
    setOffset: (Int) -> Unit,
    tag: String = "",
) {
    val heroImageModifier = Modifier
        .fillMaxWidth()
        .aspectRatio(RESTAURANT_IMAGE_ASPECT_RATIO)
        .onGloballyPositioned { setOffset(it.size.height) }
        .tag(tag)
    if (inProgress) {
        Box(modifier = heroImageModifier.shimmerBackground())
    } else {
        RemoteImage(
            modifier = heroImageModifier,
            imageUrl = imageUrl,
        )
    }
}
