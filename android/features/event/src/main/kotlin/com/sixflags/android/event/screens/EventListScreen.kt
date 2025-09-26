package com.sixflags.android.event.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import com.sixflags.android.core.ui.components.EventCard
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.EVENT_LIST_CARD_HEIGHT_RATIO
import com.sixflags.android.core.ui.core.UiConstants.LIST_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_30
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_85
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.EventListContentYOffset
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.event.R
import com.sixflags.android.event.components.EmptyState
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.event.presentation.eventlist.EventListViewModel
import com.sixflags.kmp.event.presentation.eventlist.model.EventListAction.Retry
import com.sixflags.kmp.event.presentation.eventlist.model.EventListState
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON

@Composable
fun EventListScreen(
    viewModel: EventListViewModel,
    navigateBack: () -> Unit,
    navigateToEventDetails: (String) -> Unit,
    navigateToGamingHouse: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()

    ScreenScroller(listState = listState)
    Screen(
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        EventListScreenContent(
            state = state,
            listState = listState,
            navigateBack = navigateBack,
            navigateToEventDetails = {
                navigateToEventDetails(it.url.orEmpty())
                viewModel.logEventViewAnalyticsEvent(it)
            },
            navigateToGamingHouse = navigateToGamingHouse,
        )
    }
}

@Composable
private fun EventListScreenContent(
    state: EventListState,
    listState: LazyListState,
    navigateBack: () -> Unit,
    navigateToEventDetails: (EventUiModel) -> Unit,
    navigateToGamingHouse: () -> Unit,
) {
    val scrollOffset = EventListContentYOffset.toPx()
    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > scrollOffset ||
                listState.firstVisibleItemIndex > ZERO
        }
    }

    LazyColumn(
        state = listState,
        contentPadding =
        PaddingValues(
            bottom = SpacingXXXXLarge,
        ),
        verticalArrangement = Arrangement.spacedBy(SpacingXXLarge),
    ) {
        item {
            Toolbar(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        top = SpacingLarge,
                        start = SpacingXXSmall,
                        end = SpacingLarge,
                    ),
                navigateBack = navigateBack,
            )
        }

        when {
            state.inProgress -> loadingContentItems()
            state.errorMessage == null -> {
                contentItems(
                    state = state,
                    navigateToEventDetails = navigateToEventDetails,
                    navigateToGamingHouse = navigateToGamingHouse,
                )
            }
        }
    }

    FloatingBackButton(
        isVisible = showAltBackButton,
        navigateBack = navigateBack,
    )
}

private fun LazyListScope.loadingContentItems() {
    item {
        Box(
            modifier =
            Modifier
                .fillMaxWidth(PERCENT_85)
                .padding(horizontal = SpacingLarge)
                .height(LoadingTitleTextHeight)
                .shimmerBackground(RoundedCornerShape(PERCENT_HALF)),
        )
    }
    items(LIST_LOADING_ITEM_COUNT) {
        LoadingCard(
            modifier = Modifier.padding(horizontal = SpacingLarge),
        )
    }
}

private fun LazyListScope.contentItems(
    state: EventListState,
    navigateToEventDetails: (EventUiModel) -> Unit,
    navigateToGamingHouse: () -> Unit,
) {
    item {
        SixflagsText.H4(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            text = state.titleText,
        )
    }

    items(state.events) { event ->
        EventCard(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            event = event,
            onEventClick = {
                if (event.isGamingHouse) {
                    navigateToGamingHouse()
                } else {
                    navigateToEventDetails(event)
                }
            },
        )
    }

    if (state.events.isEmpty()) {
        item { EmptyState() }
    }
}

@Composable
private fun LoadingCard(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(PERCENT_HALF)

    Card(
        modifier =
        modifier
            .fillMaxWidth()
            .aspectRatio(EVENT_LIST_CARD_HEIGHT_RATIO),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .shimmerBackground()
                .padding(SpacingLarge),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Box(
                modifier =
                Modifier
                    .fillMaxWidth(PERCENT_30)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )

            VerticalSpacer(SpacingXXXSmall)

            Box(
                modifier =
                Modifier
                    .fillMaxWidth(PERCENT_80)
                    .height(LoadingTitleTextHeight)
                    .shimmerBackground(shape),
            )
        }
    }
}

@Composable
private fun Toolbar(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
) {
    Row(
        modifier =
        modifier
            .fillMaxWidth()
            .height(ToolbarHeightCollapsed),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundedIconButton(
            modifier =
            Modifier
                .tag(BACK_BUTTON),
            backgroundColor = White,
            iconRes = R.drawable.ic_back,
            iconTint = ColorPrimary,
            onClick = navigateBack,
        )
    }
}

@Composable
private fun FloatingBackButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    navigateBack: () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
    ) {
        RoundedIconButton(
            modifier =
            modifier
                .statusBarsPadding()
                .padding(SpacingLarge)
                .tag(BACK_BUTTON),
            iconRes = R.drawable.ic_back,
            backgroundColor = ColorPrimary,
            iconTint = White,
            onClick = navigateBack,
        )
    }
}
