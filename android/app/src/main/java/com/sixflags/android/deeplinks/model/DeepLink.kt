package com.sixflags.android.deeplinks.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class DeepLink(
    val id: String,
    val type: DeepLinkType,
    val url: String?,
)
