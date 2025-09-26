package com.sixflags.android.core.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.sixflags.android.core.ui.core.UiConstants.PARALLAX_SCROLL_OFFSET
import com.sixflags.android.core.ui.core.UiConstants.ZERO

/**
 * An implementation of a [LazyColumn] that has a hero composable as the first item in the list
 * with parallax scroll offset.
 */
@Composable
fun HeroLazyColumn(
    listState: LazyListState,
    hero: @Composable (Modifier) -> Unit,
    content: LazyListScope.() -> Unit,
) {
    val heroTranslation by remember {
        derivedStateOf {
            if (listState.layoutInfo.visibleItemsInfo.isNotEmpty() &&
                listState.firstVisibleItemIndex == 0
            ) {
                listState.firstVisibleItemScrollOffset * PARALLAX_SCROLL_OFFSET
            } else {
                ZERO
            }
        }
    }
    LazyColumn(
        state = listState,
    ) {
        item {
            hero(
                Modifier.graphicsLayer {
                    translationY = heroTranslation
                },
            )
        }
        content()
    }
}
