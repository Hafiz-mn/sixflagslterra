package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.layout.ContentScale.Companion.Inside
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.imageRequest
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal

@Composable
fun RemoteImage(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    scale: ContentScale = Crop,
    colorFilter: ColorFilter? = null,
    @DrawableRes fallbackResId: Int = R.drawable.img_placeholder,
) {
    val context = LocalContext.current
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var hasFailed by rememberSaveable { mutableStateOf(false) }
    val imageRequest = remember(imageUrl, fallbackResId) {
        imageRequest(
            context = context,
            imageUrl = imageUrl.orEmpty(),
            onStart = {
                isLoading = true
            },
            onError = {
                isLoading = false
                hasFailed = true
            },
            onSuccess = {
                isLoading = false
                hasFailed = false
            },
            fallbackResId = fallbackResId,
        )
    }

    val innerModifier = when {
        isLoading -> modifier.shimmerBackground()
        hasFailed -> modifier.padding(SpacingNormal)
        else -> modifier
    }.fillMaxWidth()
    AsyncImage(
        modifier = innerModifier,
        model = imageRequest,
        contentDescription = null,
        contentScale = if (hasFailed) Inside else scale,
        colorFilter = colorFilter,
    )
}
