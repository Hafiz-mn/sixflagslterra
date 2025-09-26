package com.sixflags.android.core.ui.components.toolbar

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed

data class CollapsedToolbarState(
    val isCollapsed: Boolean,
    val height: Dp,
) {
    companion object {

        private const val KEY_IS_COLLAPSED = "isCollapsed"
        private const val KEY_PADDING = "topPadding"

        val Saver = mapSaver(
            save = { state ->
                mapOf(
                    KEY_IS_COLLAPSED to state.isCollapsed,
                    KEY_PADDING to state.height.value,
                )
            },
            restore = { map ->
                CollapsedToolbarState(
                    isCollapsed = map[KEY_IS_COLLAPSED] as Boolean,
                    height = Dp(map[KEY_PADDING] as Float),
                )
            },
        )
    }
}

@Composable
fun rememberCollapsedToolbarState(listState: LazyListState): CollapsedToolbarState {
    // Calculates if the list has scroll through 40% of the first item or further, if so the
    // state is updated to isCollapsed = true
    val isCollapsed by remember {
        derivedStateOf {
            val firstItemHeight = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
            val distanceScrolled =
                listState.firstVisibleItemScrollOffset.toFloat() / firstItemHeight.toFloat()
            listState.firstVisibleItemIndex >= 1 || distanceScrolled > UiConstants.PERCENT_40
        }
    }
    val topPadding = ToolbarHeightCollapsed + SpacingNormal + StatusBarHeight
    return rememberSaveable(inputs = arrayOf(isCollapsed), saver = CollapsedToolbarState.Saver) {
        CollapsedToolbarState(
            isCollapsed = isCollapsed,
            height = topPadding,
        )
    }
}
