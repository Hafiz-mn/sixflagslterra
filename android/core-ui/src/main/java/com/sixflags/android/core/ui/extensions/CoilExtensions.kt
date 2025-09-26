package com.sixflags.android.core.ui.extensions

import android.content.Context
import androidx.annotation.DrawableRes
import coil.request.ImageRequest

fun imageRequest(
    context: Context,
    imageUrl: String,
    onStart: () -> Unit = {},
    onError: () -> Unit = {},
    onSuccess: () -> Unit = {},
    @DrawableRes fallbackResId: Int,
): ImageRequest = ImageRequest.Builder(context)
    .data(imageUrl)
    .listener(
        onStart = { onStart() },
        onError = { _, _ -> onError() },
        onSuccess = { _, _ -> onSuccess() },
    )
    .error(fallbackResId)
    .build()
