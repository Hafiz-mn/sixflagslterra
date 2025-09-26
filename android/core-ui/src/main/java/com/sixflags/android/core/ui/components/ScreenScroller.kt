package com.sixflags.android.core.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.sixflags.android.core.ui.core.LocalNavigationScrollHandler

@Composable
fun ScreenScroller(listState: LazyListState) {
    val navigationScrollHandler = LocalNavigationScrollHandler.current
    LaunchedEffect(Unit) {
        navigationScrollHandler.observeScrollEvents.collect {
            listState.animateScrollToItem(0)
        }
    }
}
