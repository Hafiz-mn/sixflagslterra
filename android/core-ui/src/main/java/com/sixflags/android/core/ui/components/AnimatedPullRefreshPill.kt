package com.sixflags.android.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.PullRefreshState
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXXXSmall
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.core.ui.utils.PullRefreshScreen
import com.sixflags.android.core.ui.utils.PullRefreshScreen.MY_PASSES
import com.sixflags.android.core.ui.utils.PullRefreshScreenStateProvider
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun BoxScope.AnimatedPullRefreshPill(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    isRefreshing: Boolean,
    pullRefreshState: PullRefreshState,
    screen: PullRefreshScreen,
) {
    val hasAlreadyDisplayed = PullRefreshScreenStateProvider.hasDisplayed(screen)
    var displayRefreshPill by rememberSaveable { mutableStateOf(false) }

    fun hideRefreshPill() {
        displayRefreshPill = false
        if (!hasAlreadyDisplayed) {
            PullRefreshScreenStateProvider.addScreen(screen)
        }
    }

    LaunchedEffect(Unit) {
        delay(DELAY_HALF_SECOND)
        displayRefreshPill = true
        delay(DELAY_HIDE_PILL)
        hideRefreshPill()
    }
    if (listState.firstVisibleItemScrollOffset > 0) {
        hideRefreshPill()
    }
    AnimatedVisibility(
        modifier = Modifier
            .align(TopCenter)
            .padding(top = StatusBarHeight),
        visible = displayRefreshPill && !isRefreshing && !hasAlreadyDisplayed,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(PERCENT_HALF))
                .background(TertiaryLight)
                .padding(vertical = SpacingXXXSmall),
            verticalAlignment = CenterVertically,
        ) {
            HorizontalSpacer(size = SpacingXXXSmall)
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_down),
                contentDescription = null,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.H6(
                modifier = Modifier.tag(HEADER_SUBTITLE),
                text = stringResource(id = R.string.General_PullRefresh).uppercase(),
                textColor = ColorPrimary,
                letterSpacing = LetterSpacingTwentyPercent,
                textSize = TextSizeXXXSmall,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_down),
                contentDescription = null,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
        }
    }
    PullRefreshIndicator(
        modifier = Modifier.align(TopCenter).padding(top = SpacingLarge),
        refreshing = isRefreshing,
        state = pullRefreshState,
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Preview
@Composable
private fun PullRefreshPill_Preview() {
    Box {
        AnimatedPullRefreshPill(
            listState = rememberLazyListState(),
            isRefreshing = true,
            pullRefreshState = rememberPullRefreshState(refreshing = true, onRefresh = {}),
            screen = MY_PASSES,
        )
    }
}

private const val DELAY_HALF_SECOND = 500L
private const val DELAY_HIDE_PILL = 3_000L // 3 seconds
