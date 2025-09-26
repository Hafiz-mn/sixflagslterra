package com.sixflags.android.show.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.LIST_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_85
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.EventListContentYOffset
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.MenuFilterBackground
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.show.components.ShowCard
import com.sixflags.android.show.components.UpcomingShowCard
import com.sixflags.kmp.show.presentation.showlist.ShowListViewModel
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.Retry
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.SelectShowTypeFilter
import com.sixflags.kmp.show.presentation.showlist.model.ShowListState
import com.sixflags.kmp.show.presentation.showlist.model.ShowTypeFilterUiModel
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.FILTER
import com.sixflags.kmp.utils.UiTags.Common.FILTER_SELECTED
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE

@Composable
internal fun ShowListScreen(
    viewModel: ShowListViewModel,
    navigateBack: () -> Unit,
    navigateToShowDetails: (Int) -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()

    ScreenScroller(listState = listState)
    Screen(
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        ShowListScreenContent(
            state = state,
            listState = listState,
            navigateBack = navigateBack,
            navigateToShowDetails = navigateToShowDetails,
            onFilterClick = {
                viewModel.onViewAction(SelectShowTypeFilter(it.type))
            },
        )
    }
}

@Composable
private fun ShowListScreenContent(
    state: ShowListState,
    listState: LazyListState,
    navigateBack: () -> Unit,
    onFilterClick: (ShowTypeFilterUiModel) -> Unit,
    navigateToShowDetails: (Int) -> Unit,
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
            state.shows.isEmpty() -> emptyShowsState()
            else -> {
                contentItems(
                    state = state,
                    onFilterClick = onFilterClick,
                    navigateToShowDetails = navigateToShowDetails,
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
    state: ShowListState,
    onFilterClick: (ShowTypeFilterUiModel) -> Unit,
    navigateToShowDetails: (Int) -> Unit,
) {
    item {
        SixflagsText.H4(
            modifier =
            Modifier
                .padding(horizontal = SpacingLarge)
                .tag(HEADER_TITLE),
            text = state.titleText,
        )
    }

    if (state.showTypeFilters.isNotEmpty()) {
        item {
            CategoryFilterRow(
                filters = state.showTypeFilters.toImmutableList(),
                onFilterClick = onFilterClick,
            )
        }
    }

    items(state.shows) { show ->
        if (show.isUpcoming) {
            UpcomingShowCard(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                show = show,
                onShowClick = { navigateToShowDetails(show.id) },
            )
        } else {
            ShowCard(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                show = show,
                onShowClick = { navigateToShowDetails(show.id) },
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

@Composable
private fun CategoryFilterRow(
    modifier: Modifier = Modifier,
    filters: ImmutableList<ShowTypeFilterUiModel>,
    onFilterClick: (ShowTypeFilterUiModel) -> Unit,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(SpacingLarge),
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
    ) {
        items(filters) { filter ->
            val bgColor by animateColorAsState(
                targetValue = if (filter.isSelected) ColorPrimary else MenuFilterBackground,
            )
            val textColor by animateColorAsState(
                targetValue = if (filter.isSelected) White else ColorPrimary,
            )
            PillButton(
                modifier = Modifier.tag(if (filter.isSelected) FILTER_SELECTED else FILTER),
                onClick = { onFilterClick(filter) },
                backgroundColor = bgColor,
            ) {
                SixflagsText.Button(
                    text = filter.label,
                    textColor = textColor,
                )
            }
        }
    }
}

private fun LazyListScope.emptyShowsState() {
    item {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .padding(SpacingLarge),
            verticalArrangement = Center,
            horizontalAlignment = CenterHorizontally,
        ) {
            SixflagsText.H5(
                text = stringResource(id = R.string.Shows_EmptyState_Title),
                textColor = ColorPrimary,
            )
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsText.Body(
                text = stringResource(id = R.string.Shows_EmptyState_Caption),
                textColor = Tertiary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
    }
}
