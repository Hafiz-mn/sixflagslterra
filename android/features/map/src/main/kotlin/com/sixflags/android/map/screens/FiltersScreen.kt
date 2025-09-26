package com.sixflags.android.map.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.ROTATION_180
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.BorderXSmall
import com.sixflags.android.core.ui.theme.Dimens.ChildFilterDividerStartIndent
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.WhiteFadeOutGradientColors
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.map.R
import com.sixflags.kmp.map.presentation.filters.FiltersViewModel
import com.sixflags.kmp.map.presentation.filters.model.FilterUiModel
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ApplyFilters
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ToggleFilter
import com.sixflags.kmp.map.presentation.filters.model.FiltersState
import com.sixflags.kmp.map.presentation.filters.model.SelectedState
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.ALL
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.NONE
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.PART
import com.sixflags.kmp.utils.UiTags.Filters.FILTER_APPLY
import com.sixflags.kmp.utils.UiTags.Filters.FILTER_CANCEL
import com.sixflags.kmp.utils.UiTags.Filters.FILTER_CHECK_BOX
import com.sixflags.kmp.utils.UiTags.Filters.FILTER_NAME

@Composable
fun FiltersScreen(
    viewModel: FiltersViewModel,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)

    LaunchedEffect(state.shouldNavigateBackToMap) {
        if (state.shouldNavigateBackToMap) {
            navigateBack()
        }
    }

    Screen(
        isLoading = state.inProgress,
        backgroundColor = White,
    ) {
        FiltersScreenContent(
            state = state,
            toggleFilter = { id ->
                viewModel.onViewAction(ToggleFilter(filterId = id))
            },
            applyFilters = {
                viewModel.onViewAction(ApplyFilters)
            },
            onCancel = navigateBack,
        )
    }
}

@Composable
private fun FiltersScreenContent(
    state: FiltersState,
    toggleFilter: (id: Int) -> Unit,
    applyFilters: () -> Unit,
    onCancel: () -> Unit,
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier.padding(
            top = StatusBarHeight + SpacingNormal,
        ),
    ) {
        HeaderWidget(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            onCancel = onCancel,
        )
        VerticalSpacer(SpacingXSmall)
        FiltersList(
            listState = listState,
            filters = state.filters.toImmutableList(),
            toggleFilter = toggleFilter,
            modifier = Modifier.weight(ONE),
        )
        if (!state.inProgress) {
            Box(
                modifier = Modifier
                    .background(verticalGradient(colors = WhiteFadeOutGradientColors))
                    .padding(vertical = SpacingMedium),
            ) {
                SixflagsButton.Primary(
                    text = stringResource(id = R.string.Filters_ApplyButton_Label),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingLarge)
                        .tag(FILTER_APPLY),
                    onClick = applyFilters,
                )
            }
            VerticalSpacer(NavigationBarHeight)
        }
    }
}

@Composable
private fun HeaderWidget(
    modifier: Modifier = Modifier,
    onCancel: () -> Unit,
) {
    Row(
        verticalAlignment = CenterVertically,
        horizontalArrangement = SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        SixflagsText.H5(
            text = stringResource(id = R.string.Filters_ShowMe_Label),
            textColor = PrimaryNavyBlue,
        )
        SixflagsText.Button(
            text = stringResource(id = R.string.Action_Cancel),
            textColor = SecondaryDarkBlue,
            modifier = Modifier
                .clickable(onClick = onCancel)
                .tag(FILTER_CANCEL),
        )
    }
}

@Composable
private fun FiltersList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    filters: ImmutableList<FilterUiModel>,
    toggleFilter: (id: Int) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
    ) {
        items(filters) { parentFilter ->
            var isExpanded by rememberSaveable {
                mutableStateOf(parentFilter.children.any { it.isSelected == ALL })
            }
            val rotationAngle: Float by animateFloatAsState(if (isExpanded) ROTATION_180 else ZERO)

            FilterItemWidget(
                filter = parentFilter,
                isAtTopLevel = true,
                onExpand = {
                    isExpanded = !isExpanded
                },
                onClick = { toggleFilter(parentFilter.id) },
                rotationAngle = rotationAngle,
            )
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column {
                    parentFilter.children.forEach { childFilter ->
                        FilterItemWidget(
                            modifier = Modifier.padding(start = SpacingNormal),
                            isAtTopLevel = false,
                            filter = childFilter,
                            onClick = { toggleFilter(childFilter.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterItemWidget(
    modifier: Modifier = Modifier,
    filter: FilterUiModel,
    isAtTopLevel: Boolean,
    onExpand: () -> Unit = {},
    onClick: () -> Unit,
    rotationAngle: Float = ZERO,
) {
    Column {
        Row(
            verticalAlignment = CenterVertically,
            horizontalArrangement = SpaceBetween,
            modifier = modifier.padding(vertical = SpacingLarge),
        ) {
            CheckBoxWidget(
                modifier = Modifier.padding(start = SpacingLarge),
                selectedState = filter.isSelected,
                onClick = onClick,
            )
            HorizontalSpacer(SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                text = filter.name,
                textColor = PrimaryNavyBlue,
                textSize = if (isAtTopLevel) TextSizeLarge else TextSizeDefault,
                modifier = Modifier
                    .weight(ONE)
                    .tag(FILTER_NAME),
            )
            if (isAtTopLevel && filter.children.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .padding(end = SpacingLarge)
                        .clickable(onClick = onExpand),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = null,
                        modifier = Modifier.rotate(rotationAngle),
                    )
                }
            }
        }
        ColumnDivider(
            startIndent = if (!isAtTopLevel) ChildFilterDividerStartIndent else Zero,
        )
    }
}

@Composable
private fun CheckBoxWidget(
    modifier: Modifier = Modifier,
    selectedState: SelectedState,
    onClick: () -> Unit,
) {
    var innerModifier = modifier
        .tag(FILTER_CHECK_BOX)
        .size(IconDefault)
        .clip(RoundedCornerShape(RadiusSmall))

    innerModifier = when (selectedState) {
        PART, ALL -> {
            innerModifier.background(SecondaryDarkBlue)
        }

        else -> {
            innerModifier.border(BorderStroke(BorderXSmall, Color.Black))
        }
    }

    Box(modifier = innerModifier.clickable(onClick = onClick)) {
        when (selectedState) {
            NONE -> {}
            PART -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_dash),
                    contentDescription = null,
                    modifier = Modifier.align(Center),
                )
            }

            ALL -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.align(Center),
                )
            }
        }
    }
}
