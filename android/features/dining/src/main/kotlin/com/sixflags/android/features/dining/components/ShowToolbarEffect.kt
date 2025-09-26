package com.sixflags.android.features.dining.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import com.sixflags.android.core.ui.core.UiConstants.DINING_MENU_TOOLBAR_VISIBILITY_OFFSET

@Composable
fun rememberShowToolbarState(listState: LazyListState): State<Boolean> {
    return remember {
        derivedStateOf {
            (
                listState.firstVisibleItemIndex == 1 &&
                    listState.firstVisibleItemScrollOffset > DINING_MENU_TOOLBAR_VISIBILITY_OFFSET
                ) || listState.firstVisibleItemIndex > 1
        }
    }
}
