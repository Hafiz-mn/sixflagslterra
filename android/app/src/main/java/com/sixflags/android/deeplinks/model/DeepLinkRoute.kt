package com.sixflags.android.deeplinks.model

import androidx.compose.runtime.Immutable
import com.sixflags.android.navigation.BottomTab

@Immutable
data class DeepLinkRoute(
    val parkId: Int?,
    val tab: BottomTab,
    val routes: List<String>,
)
