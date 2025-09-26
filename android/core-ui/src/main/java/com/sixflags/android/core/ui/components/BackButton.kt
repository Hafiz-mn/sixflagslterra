package com.sixflags.android.core.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.core.UiConstants.HERO_IMAGE_SCROLL_OFFSET
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON

/**
 * Displays the back button on a screen, and inverts the button background and icon tint based on
 * the scroll state of the screen
 */
@Composable
fun BackButton(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    screenHasHeroImage: Boolean,
    listState: LazyListState,
) {
    val screenIsScrolled by remember {
        derivedStateOf {
            if (screenHasHeroImage
            ) {
                (
                    listState.firstVisibleItemIndex == 1 &&
                        listState.firstVisibleItemScrollOffset > HERO_IMAGE_SCROLL_OFFSET
                    ) ||
                    listState.firstVisibleItemIndex > 0
            } else {
                listState.firstVisibleItemIndex > 0
            }
        }
    }

    val screenTopPadding = PaddingValues(
        horizontal = SpacingLarge,
        vertical = StatusBarHeight + SpacingLarge,
    )
    RoundedIconButton(
        modifier = modifier
            .tag(BACK_BUTTON)
            .padding(screenTopPadding),
        backgroundColor = if (screenIsScrolled) ColorPrimary else White,
        iconRes = R.drawable.ic_back,
        iconTint = if (screenIsScrolled) White else ColorPrimary,
        onClick = navigateBack,
    )
}
