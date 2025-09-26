package com.sixflags.android.home.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SearchRow
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.home.R
import com.sixflags.android.home.components.ParkListItemWidget
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.ParkSelected
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.ORIGIN_PARK_LIST
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.ORIGIN_SEARCH
import com.sixflags.kmp.home.presentation.selectpark.list.SelectParkListViewModel
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ToggleSearch
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.UpdateSearchTextFilterParks
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListState
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.StateHeader
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.ParkList.NO_RESULTS
import com.sixflags.kmp.utils.UiTags.ParkList.PARKS_BY_REGION
import com.sixflags.kmp.utils.UiTags.ParkList.SEARCH_PARK_FIELD
import org.koin.androidx.compose.get

@Composable
fun SelectParkListScreen(
    viewModel: SelectParkListViewModel,
    shouldReplaceStack: Boolean,
    onParkSelected: (parkId: Int) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateBack: () -> Unit,
    navigateToMap: () -> Unit,
) {
    val context = LocalContext.current

    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)
    SelectParkListScreenContent(
        state = state,
        navigateBack = navigateBack,
        navigateToPark = { parkId ->
            if (parkId == SAFARI_PARK_ID) {
                navigateToWebView(context, state.safariAdventureUrl)
            } else if (parkId == SAVANNAH_PARK_ID) {
                navigateToWebView(context, state.savannahAdventureUrl)
            } else if (shouldReplaceStack) {
                viewModel.onViewAction(ExplorePark(parkId))
            } else {
                onParkSelected(parkId)
            }
        },
        navigateToMap = navigateToMap,
        toggleSearch = { viewModel.onViewAction(ToggleSearch()) },
        searchParks = { viewModel.onViewAction(UpdateSearchTextFilterParks(it)) },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("LongMethod")
@Composable
private fun SelectParkListScreenContent(
    state: SelectParkListState,
    navigateBack: () -> Unit,
    navigateToPark: (parkId: Int) -> Unit,
    navigateToMap: () -> Unit,
    toggleSearch: () -> Unit,
    searchParks: (String) -> Unit,
) {
    val analyticsHandler: AnalyticsHandler = get()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val softKeyboard = LocalSoftwareKeyboardController.current

    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > SCROLL_OFFSET ||
                listState.firstVisibleItemIndex > ZERO
        }
    }

    fun clearFocus() {
        focusManager.clearFocus()
        softKeyboard?.hide()
    }

    val gestureDetectModifier =
        Modifier.pointerInput(Unit) {
            detectDragGestures { _, _ -> clearFocus() }
            detectTapGestures { clearFocus() }
        }

    LaunchedEffect(key1 = listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            clearFocus()
        }
    }

    LaunchedEffect(key1 = state.isSearching) {
        if (!state.isSearching) {
            clearFocus()
        }
    }

    Screen(backgroundColor = White) {
        Column(
            modifier = gestureDetectModifier,
        ) {
            LazyColumn(
                modifier = Modifier.padding(top = StatusBarHeight + SpacingLarge),
                contentPadding = PaddingValues(bottom = NavigationBarHeight + SpacingXXXXLarge),
                state = listState,
            ) {
                item {
                    SelectParkListToolbar(
                        navigateBack = navigateBack,
                        searchParks = searchParks,
                        searchQuery = state.searchText,
                        isSearchEnabled = state.isSearching,
                        toggleSearch = toggleSearch,
                        onImeAction = { clearFocus() },
                    )
                }

                item {
                    if (state.isSearching && state.listItems.isEmpty()) {
                        SixflagsText.Body(
                            modifier =
                            Modifier
                                .tag(NO_RESULTS)
                                .fillMaxWidth()
                                .padding(SpacingLarge),
                            text =
                            stringResource(
                                id = R.string.General_NoResultsFound,
                                state.searchText,
                            ),
                            textAlign = Center,
                        )
                    }
                }
                state.listItems.forEachIndexed { index, item ->
                    when (item) {
                        is StateHeader -> {
                            stickyHeader(key = item.stateText) {
                                StateHeader(
                                    modifier =
                                    Modifier
                                        .animateItemPlacement()
                                        .tag(PARKS_BY_REGION),
                                    state = item.stateText,
                                )
                            }
                        }

                        is SelectParkUiModel -> {
                            item(key = item.parkId) {
                                ParkListItemWidget(
                                    modifier =
                                    Modifier
                                        .animateItemPlacement()
                                        .animateContentSize(),
                                    park = item,
                                    onClick = {
                                        logParkSelectedEvent(
                                            searchText = state.searchText,
                                            analyticsHandler = analyticsHandler,
                                            park = item,
                                        )
                                        navigateToPark(item.parkId)
                                    },
                                )
                                if (index != state.listItems.lastIndex) {
                                    ColumnDivider()
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showAltBackButton,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
        ) {
            BackButton(
                modifier = Modifier.padding(start = SpacingLarge, top = SpacingXXXLarge),
                backgroundColor = ColorPrimary,
                foregroundColor = White,
                onClick = navigateBack,
            )
        }

        AnimatedVisibility(
            modifier =
            Modifier
                .align(BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = SpacingNormal),
            visible = !state.isSearching,
        ) {
            ShowOnMapButton(
                onClick = navigateToMap,
            )
        }
    }
}

private fun logParkSelectedEvent(
    searchText: String,
    analyticsHandler: AnalyticsHandler,
    park: SelectParkUiModel,
) {
    if (searchText.isNotEmpty()) {
        analyticsHandler.logEvent(
            ParkSelected(
                origin = ORIGIN_SEARCH,
                parkId = park.parkId,
                parkName = park.name,
                searchQuery = searchText,
            ),
        )
    } else {
        analyticsHandler.logEvent(
            ParkSelected(
                origin = ORIGIN_PARK_LIST,
                parkId = park.parkId,
                parkName = park.name,
            ),
        )
    }
}

@Composable
private fun StateHeader(
    modifier: Modifier = Modifier,
    state: String,
) {
    SixflagsText.Body(
        modifier =
        modifier
            .fillMaxWidth()
            .background(White)
            .padding(start = PaddingScreen, bottom = SpacingXXSmall, top = SpacingXXSmall),
        text = state,
        textSize = TextSizeSmall,
    )
}

@Composable
private fun SelectParkListToolbar(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    toggleSearch: () -> Unit,
    searchParks: (String) -> Unit,
    searchQuery: String,
    isSearchEnabled: Boolean,
    onImeAction: KeyboardActionScope.() -> Unit,
) {
    Column(
        modifier = modifier.padding(horizontal = PaddingScreen),
    ) {
        AnimatedVisibility(visible = !isSearchEnabled) {
            Column {
                BackButton(
                    modifier = Modifier.tag(BACK_BUTTON),
                    backgroundColor = White,
                    onClick = navigateBack,
                )
                VerticalSpacer(size = SpacingLarge)
                SixflagsText.H4(
                    text = stringResource(id = R.string.SelectPark_Title),
                    textColor = Color.Black,
                )
                VerticalSpacer(size = SpacingNormal)
            }
        }
        SearchRow(
            modifier = Modifier.tag(SEARCH_PARK_FIELD),
            toggleSearch = toggleSearch,
            placeholderText = stringResource(id = R.string.SelectPark_Search_Placeholder),
            onTextChange = searchParks,
            text = searchQuery,
            isSearchEnabled = isSearchEnabled,
            onImeAction = onImeAction,
        )
    }
}

@Composable
private fun BackButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorBackground,
    foregroundColor: Color = ColorPrimary,
    onClick: () -> Unit,
) {
    RoundedIconButton(
        modifier = modifier,
        iconRes = R.drawable.ic_back,
        backgroundColor = backgroundColor,
        iconTint = foregroundColor,
        onClick = onClick,
    )
}

@Composable
private fun ShowOnMapButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier =
        modifier
            .shadow(ElevationDefault, shape = RoundedCornerShape(PERCENT_HALF))
            .background(White)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingNormal, vertical = SpacingXXSmall),
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_map_pin),
            contentDescription = null,
            tint = ColorPrimary,
        )
        HorizontalSpacer(size = SpacingXSmall)
        SixflagsText.Button(
            text = stringResource(id = R.string.SelectPark_Action_ShowOnMap),
            textColor = ColorPrimary,
        )
    }
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun SelectParkListToolbar_Preview() {
    Column {
        SelectParkListToolbar(
            navigateBack = {},
            toggleSearch = {},
            searchParks = {},
            searchQuery = "",
            isSearchEnabled = false,
            onImeAction = {},
        )
        Spacer(
            modifier =
            Modifier
                .height(SpacingLarge)
                .background(Color.Black),
        )
        SelectParkListToolbar(
            navigateBack = {},
            toggleSearch = {},
            searchParks = {},
            searchQuery = "My search text",
            isSearchEnabled = true,
            onImeAction = {},
        )
    }
}

@Preview
@Composable
private fun ShowOnMapButton_Preview() {
    ShowOnMapButton(onClick = {})
}

private const val SCROLL_OFFSET = 200
private const val SAFARI_PARK_ID = 49
private const val SAVANNAH_PARK_ID = 50
