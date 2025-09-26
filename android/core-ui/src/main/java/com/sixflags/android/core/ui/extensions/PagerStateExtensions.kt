package com.sixflags.android.core.ui.extensions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState

@OptIn(ExperimentalFoundationApi::class)
fun PagerState.scrollPosition(pageCount: Int): Float {
    return (currentPage + currentPageOffsetFraction).coerceIn(
        0f,
        (pageCount - 1)
            .coerceAtLeast(0)
            .toFloat(),
    )
}
