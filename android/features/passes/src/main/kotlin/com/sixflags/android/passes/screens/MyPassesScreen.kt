package com.sixflags.android.passes.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring.DampingRatioLowBouncy
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation.Horizontal
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.AnimatedPullRefreshPill
import com.sixflags.android.core.ui.components.EditLicensePlateButton
import com.sixflags.android.core.ui.components.GoogleWalletButton
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SpeedyParkingModal
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.AddOnsCarousel
import com.sixflags.android.core.ui.components.contentlist.CarouselWidget
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.contentlist.TooltipWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsCollapsedToolbar
import com.sixflags.android.core.ui.components.toolbar.SixflagsHeader
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.immutableListOf
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.removeHorizontalPadding
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorButtonSecondary
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.PassesEmptyStateHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.SixFlagsShapes
import com.sixflags.android.core.ui.theme.SpeedyPassColor
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.core.ui.utils.PullRefreshScreen.MY_PASSES
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.GamingHousePassCard
import com.sixflags.android.passes.components.MyNewPassCard
import com.sixflags.android.passes.components.MyPassCard
import com.sixflags.android.passes.components.MyPassesEmptyWidget
import com.sixflags.android.passes.components.PassPerforatedDivider
import com.sixflags.android.passes.utils.LocalGoogleWalletClient
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.Alert
import com.sixflags.kmp.core.ui.service.model.AndroidWalletItem
import com.sixflags.kmp.passes.presentation.model.PassUiModel
import com.sixflags.kmp.passes.presentation.model.TicketUiModel
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.AddToWallet
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.FilterPasses
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.Refresh
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesFilterUiModel
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesModalSheet
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesState
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType
import com.sixflags.kmp.utils.UiTags
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Suppress("LongMethod", "TooManyFunctions")
@Composable
fun MyPassesScreen(
    viewModel: MyPassesViewModel,
    navigateToScanPass: () -> Unit,
    navigateToPassDetail: (String) -> Unit,
    navigateToTicketDetail: (Long) -> Unit,
    navigateToBuyPasses: () -> Unit,
    navigateToEditLicensePlate: (String, EditLicensePlateInputId) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    isParkHome: Boolean,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val googleWalletClient = LocalGoogleWalletClient.current

    var currentBottomSheet: MyPassesModalSheet? by remember {
        mutableStateOf(MyPassesModalSheet.EDIT_LICENSE_PLATE)
    }

    val modalBottomSheetState =
        rememberModalBottomSheetState(
            ModalBottomSheetValue.Hidden,
            skipHalfExpanded = true,
        )

    val scope = rememberCoroutineScope()

    val openSheet = {
        scope.launch { modalBottomSheetState.show() }
    }

    val closeSheet = {
        scope.launch {
            modalBottomSheetState.hide()
        }
    }
    LaunchedEffect(key1 = state.deviceWalletItem) {
        if (state.deviceWalletItem != null) {
            val passData = (state.deviceWalletItem as AndroidWalletItem).jsonBody
            googleWalletClient.savePass(passData, activity)
        }
    }

    BackHandler {
        closeSheet()
    }

    ModalBottomSheetLayout(
        sheetState = modalBottomSheetState,
        sheetShape =
        SixFlagsShapes.large.copy(
            topStart = CornerSize(RadiusLarge),
            topEnd = CornerSize(RadiusLarge),
        ),
        sheetContent = {
            if (state.speedyEditPlatesUiModel != null) {
                if (currentBottomSheet != null) {
                    SheetLayout(
                        bottomSheetType = currentBottomSheet!!,
                        navigateToEditLicensePlate = navigateToEditLicensePlate,
                        viewModel = viewModel,
                        navigateToBuyDailySpeedyParking = {
                            navigateToWebView(
                                context,
                                state.speedyEditPlatesUiModel?.parkDailyUrl.orEmpty(),
                            )
                        },
                        navigateToBuySpeedyParking = { mediaNumber ->
                            viewModel.onViewAction(
                                MyPassesAction.OpenSpeedyDialog(
                                    mediaNumber,
                                ) {
                                    navigateToWebView(
                                        context,
                                        state.speedyEditPlatesUiModel?.parkSeasonUrl.orEmpty(),
                                    )
                                },
                            )
                        },
                        navigateToUploadSpeedyPass = {
                            navigateToScanPass()
                        },
                        closeSheet = {
                            closeSheet()
                        },
                    )
                }
            }
        },
    ) {
        MyPassesScreenContent(
            state = state,
            buyPasses = navigateToBuyPasses,
            uploadPass = navigateToScanPass,
            passBenefits = navigateToPassDetail,
            ticketDetails = navigateToTicketDetail,
            onAddOnClick = { addon ->
                navigateToWebView(context, addon.url)
            },
            filterPasses = { filter ->
                viewModel.onViewAction(FilterPasses(filter.id))
            },
            toggleNavDrawer = toggleNavDrawer,
            openUrl = { url ->
                navigateToWebView(context, url)
            },
            onRefresh = {
                viewModel.onViewAction(Refresh)
            },
            addToWallet = {
                viewModel.onViewAction(AddToWallet(it))
            },
            openEditLicensePlates = { folioId ->
                currentBottomSheet = MyPassesModalSheet.EDIT_LICENSE_PLATE
                openSheet()
                viewModel.onViewAction(MyPassesAction.ValidateSpeedyLicensePlate(folioId))
            },
            isParkHome = isParkHome,
            onRemovePassClick = { folioId ->
                viewModel.onViewAction(MyPassesAction.DisplayRemovePassDialog(folioId))
            },
            openSpeedySheet = {
                currentBottomSheet = MyPassesModalSheet.SPEEDY_CAROUSEL
                openSheet()
            },
        )
        when (val dialogState = state.dialogState) {
            is DialogState.MessageWithActions -> {
                AlertDialog(
                    title = { SixflagsText.S5(text = dialogState.title) },
                    message = {
                        SixflagsText.Body(
                            textAlign = TextAlign.Center,
                            text = dialogState.message,
                        )
                    },
                    primaryAction = {
                        SixflagsButton.Primary(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(id = R.string.Action_OK),
                            onClick = {
                                dialogState.primaryAction()
                            },
                        )
                    },
                    secondaryAction = {
                        SixflagsButton.Secondary(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .tag(UiTags.Checkout.CANCEL_REMOVE_ITEM),
                            text = stringResource(id = R.string.Action_Cancel),
                            onClick = {
                                dialogState.secondaryAction()
                            },
                        )
                    },
                    onDismissed = { dialogState.secondaryAction() },
                )
            }

            else -> {}
        }
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
fun SheetLayout(
    bottomSheetType: MyPassesModalSheet,
    navigateToEditLicensePlate: (String, EditLicensePlateInputId) -> Unit,
    navigateToBuySpeedyParking: (mediaNumber: String) -> Unit,
    navigateToUploadSpeedyPass: () -> Unit,
    navigateToBuyDailySpeedyParking: () -> Unit,
    closeSheet: () -> Unit,
    viewModel: MyPassesViewModel,
) {
    val speedyEditPlatesUiModel = viewModel.state.value.speedyEditPlatesUiModel
    when (bottomSheetType) {
        MyPassesModalSheet.EDIT_LICENSE_PLATE ->
            EditLicensePlateModalSheet(
                viewModel = viewModel,
                navigateToEditLicensePlateScreen = { folioId, inputId ->
                    navigateToEditLicensePlate(folioId, inputId)
                },
            )

        MyPassesModalSheet.SPEEDY_CAROUSEL ->
            SpeedyParkingModal(
                listFolios = speedyEditPlatesUiModel!!.seasonPasses,
                navigateToBuySpeedyParking = { mediaNumber -> navigateToBuySpeedyParking(mediaNumber) },
                navigateToUploadSpeedyPass = { navigateToUploadSpeedyPass() },
                navigateToBuyDailySpeedyParking = { navigateToBuyDailySpeedyParking() },
                hasSpeedyLogoAccess = speedyEditPlatesUiModel.hasSpeedyLogoAccess,
                dialogState = viewModel.state.value.speedyCarouselDialogState,
            )
    }
}

@Suppress("LongParameterList")
@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun MyPassesScreenContent(
    state: MyPassesState,
    buyPasses: () -> Unit,
    uploadPass: () -> Unit,
    passBenefits: (String) -> Unit,
    ticketDetails: (Long) -> Unit,
    onAddOnClick: (AddOnUiModel) -> Unit,
    filterPasses: (MyPassesFilterUiModel) -> Unit,
    toggleNavDrawer: () -> Unit,
    openUrl: (String) -> Unit,
    onRefresh: () -> Unit,
    addToWallet: (String) -> Unit,
    openEditLicensePlates: (String?) -> Unit,
    openSpeedySheet: () -> Unit,
    onRemovePassClick: (String) -> Unit,
    isParkHome: Boolean,
) {
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    val pullRefreshState =
        rememberPullRefreshState(
            refreshing = state.isRefreshing,
            onRefresh = onRefresh,
        )

    ScreenScroller(listState = listState)
    Screen(
        modifier = Modifier
            .pullRefresh(pullRefreshState)
            .background(TertiaryLight),
    ) {
        MyPassLazyColum(
            state = state,
            listState = listState,
            contentPadding = PaddingValues(top = toolbarState.height),
            buyPasses = buyPasses,
            uploadPass = uploadPass,
            passBenefits = passBenefits,
            ticketDetails = ticketDetails,
            openUrl = openUrl,
            onAddOnClick = onAddOnClick,
            filterPasses = filterPasses,
            addToWallet = addToWallet,
            openEditLicensePlates = openEditLicensePlates,
            isParkHome = isParkHome,
            openSpeedySheet = openSpeedySheet,
            onRemovePassClick = onRemovePassClick,
        )
        MyPassesToolbar(
            state = toolbarState,
            onNavigationClick = toggleNavDrawer,
            onChatClick = { state.chatUrl?.run { openUrl(this) } },
        )
        AnimatedPassUpdateTooltip(snackState = state.snackState)
        AnimatedPullRefreshPill(
            listState = listState,
            isRefreshing = state.isRefreshing,
            pullRefreshState = pullRefreshState,
            screen = MY_PASSES,
        )
    }
}

@Suppress("LongMethod", "LongParameterList")
@Composable
private fun MyPassLazyColum(
    state: MyPassesState,
    listState: LazyListState,
    contentPadding: PaddingValues,
    buyPasses: () -> Unit,
    uploadPass: () -> Unit,
    passBenefits: (String) -> Unit,
    ticketDetails: (Long) -> Unit,
    onAddOnClick: (AddOnUiModel) -> Unit,
    filterPasses: (MyPassesFilterUiModel) -> Unit,
    openUrl: (String) -> Unit,
    addToWallet: (String) -> Unit,
    openEditLicensePlates: (String?) -> Unit,
    openSpeedySheet: () -> Unit,
    onRemovePassClick: (String) -> Unit,
    isParkHome: Boolean,
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
    ) {
        item {
            SixflagsHeader(
                titleText = stringResource(id = R.string.MyPasses_Header_Title),
                captionText = stringResource(id = R.string.MyPasses_Header_Caption).uppercase(),
                showTicketCta = true,
                onTicketCtaClicked = uploadPass,
            )
        }
        if (state.gamingTickets.isEmpty() && state.passes.isEmpty() && !state.inProgress) {
            item {
                MyPassesEmptyWidget(
                    buyPassesClicked = buyPasses,
                )
                Box(
                    modifier =
                    Modifier
                        .background(White)
                        .fillMaxWidth()
                        .height(PassesEmptyStateHeight),
                )
            }
        } else if (
            (state.gamingTickets.isNotEmpty() || state.passes.isNotEmpty()) &&
            !state.inProgress
        ) {
            item {
                MyPassesCarousel(
                    tickets = state.gamingTickets.toImmutableList(),
                    passes = state.passes.toImmutableList(),
                    passFilters = state.filters.toImmutableList(),
                    onPassFilterClick = filterPasses,
                    onPassBenefitsClick = passBenefits,
                    onTicketDetailsClick = ticketDetails,
                    onAddToWallet = addToWallet,
                    openEditLicensePlates = openEditLicensePlates,
                    selectedGamingReservationId = state.selectedReservationId,
                    shouldShowSpeedy = state.shouldShowSpeedy,
                    hasSpeedyLogoAccess = state.hasAccessSpeedyLogo,
                    onRemovePassClick = onRemovePassClick,
                )
            }
            if (state.addOns.isNotEmpty()) {
                item {
                    VerticalSpacer(size = OneDp)
                    AddOnsCarousel(
                        isStartBlock = true,
                        isEndBlock = false,
                        addOns = state.addOns.toImmutableList(),
                        titleText = stringResource(id = R.string.MyPasses_Content_AddOnsHeader),
                        captionText = stringResource(id = R.string.MyPasses_Content_AddOnsCaption),
                        onAddOnClick = onAddOnClick,
                        onSeeAllClick = { openUrl(state.addOnsStoreUrl) },
                        onSpeedyClick = { openSpeedySheet() },
                    )
                }
            }
        }
        // If we are not at park home, there is no bottom navigation therefore we need
        // to add additional padding so that the content scrolls past the devices transparent
        // system navigation bars
        if (!isParkHome) {
            item {
                Box(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(NavigationBarHeight)
                        .background(Transparent),
                )
            }
        }
    }
}

@Suppress("detekt:LongMethod", "detekt:LongParameterList")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MyPassesCarousel(
    tickets: ImmutableList<TicketUiModel>,
    passes: ImmutableList<PassUiModel>,
    passFilters: ImmutableList<MyPassesFilterUiModel>,
    onPassFilterClick: (MyPassesFilterUiModel) -> Unit,
    onPassBenefitsClick: (folioId: String) -> Unit,
    onTicketDetailsClick: (id: Long) -> Unit,
    onAddToWallet: (folioId: String) -> Unit,
    openEditLicensePlates: (folioId: String?) -> Unit,
    onRemovePassClick: (folioId: String) -> Unit,
    selectedGamingReservationId: Long?,
    shouldShowSpeedy: Boolean,
    hasSpeedyLogoAccess: Boolean,
) {
    val pagerState = rememberPagerState { tickets.size + passes.size }
    LaunchedEffect(selectedGamingReservationId) {
        if (selectedGamingReservationId != null) {
            val ticketIndex = tickets.indexOfFirst { it.id == selectedGamingReservationId }
            if (ticketIndex > NO_INDEX) {
                delay(SCROLL_DELAY)
                pagerState.animateScrollToPage(ticketIndex)
            }
        }
    }
    ContentWidget(
        backgroundColor = TertiaryLight,
        roundedTopCorners = true,
    ) { contentPadding ->
        SixflagsText.H5(
            modifier =
            Modifier.padding(
                start = SpacingLarge,
                top = contentPadding.calculateTopPadding(),
            ),
            text = stringResource(id = R.string.MyPasses_Content_PassesHeader),
        )
        VerticalSpacer(size = SpacingNormal)
        MyPassesFilterRow(
            modifier = Modifier.padding(start = SpacingLarge),
            filters = passFilters,
            onFilterClick = onPassFilterClick,
        )
        CarouselWidget(
            pageCount = tickets.size + passes.size,
            pagerState = pagerState,
        ) { index ->
            if (index > tickets.size - 1) {
                val pass = passes[index - tickets.size]
                if (pass.passType == PassType.DAY && pass.hasSpeedyAssociated) {
                    if (shouldShowSpeedy) {
                        SpeedyPassCard(
                            pass = pass,
                            onEditLicensePlate = openEditLicensePlates,
                            onAddToWallet = onAddToWallet,
                            onRemovePassClick = onRemovePassClick,
                            onPassBenefitsClick = onPassBenefitsClick,
                        )
                    }
                } else {
                    PassCard(
                        pass = pass,
                        onPassBenefitsClick = onPassBenefitsClick,
                        onAddToWallet = onAddToWallet,
                        onEditLicensePlate = openEditLicensePlates,
                        hasSpeedyPass = pass.hasSpeedyAssociated,
                        hasSpeedyLogoAccess = hasSpeedyLogoAccess,
                        shouldShowSpeedy = shouldShowSpeedy,
                        onRemovePassClick = onRemovePassClick,
                    )
                }
            } else {
                val ticket = tickets[index]
                TicketCard(
                    ticket = ticket,
                    onTicketDetailsClick = onTicketDetailsClick,
                )
            }
        }
    }
}

@Composable
private fun PassCard(
    pass: PassUiModel,
    hasSpeedyPass: Boolean,
    hasSpeedyLogoAccess: Boolean,
    onEditLicensePlate: (folio: String?) -> Unit,
    onPassBenefitsClick: (folioId: String) -> Unit,
    onRemovePassClick: (folioId: String) -> Unit,
    onAddToWallet: (folioId: String) -> Unit,
    shouldShowSpeedy: Boolean = false,
) {
    Column {
        val modifier =
            if (hasSpeedyPass && shouldShowSpeedy) {
                Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = RadiusLarge,
                            topEnd = RadiusLarge,
                        ),
                    )
            } else {
                Modifier
            }
        MyNewPassCard(
            modifier = modifier,
            pass = pass,
            onRemovePassClick = onRemovePassClick,
            footerContent = {
                PassPerforatedDivider(
                    // [SpacingLarge] * 2 because we have [SpacingLarge] at start and end.
                    // modifier = Modifier.removeHorizontalPadding(SpacingLarge * 2),
                    includeEdgePerforation = true,
                    dotColor = Black,
                )
                VerticalSpacer(size = SpacingLarge)
                if (pass.passType == PassType.SEASON ||
                    pass.passType == PassType.MEMBERSHIP ||
                    pass.hasBenefitsToShow
                ) {
                    PassBenefitsRow(
                        expiryDate = pass.expiryDate.orEmpty(),
                        onBenefitsClick = {
                            onPassBenefitsClick(pass.folioId)
                        },
                    )
                }
                VerticalSpacer(size = SpacingLarge)
            },
        )
        if (hasSpeedyPass && shouldShowSpeedy) {
            EditLicensePlateButton(
                hasSpeedyLogoAccess = hasSpeedyLogoAccess,
                onClick = { onEditLicensePlate(pass.speedyRedeemableId) },
            )
        }
        VerticalSpacer(size = SpacingLarge)
        GoogleWalletButton(modifier = Modifier.clickable { onAddToWallet(pass.folioId) })
        VerticalSpacer(size = SpacingXXXSmall)
    }
}

@Composable
private fun SpeedyPassCard(
    pass: PassUiModel,
    onAddToWallet: (folioId: String) -> Unit,
    onEditLicensePlate: (folioId: String?) -> Unit,
    onRemovePassClick: (folioId: String) -> Unit,
    onPassBenefitsClick: (folioId: String) -> Unit,
) {
    Column {
        val modifier =
            Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = RadiusLarge,
                        topEnd = RadiusLarge,
                    ),
                )
                .background(SpeedyPassColor)
        MyPassCard(
            modifier = modifier,
            pass = pass,
            onRemovePassClick = { onRemovePassClick(pass.folioId) },
            footerContent = {
                PassPerforatedDivider(
                    modifier = Modifier.removeHorizontalPadding(SpacingLarge * 2),
                    includeEdgePerforation = true,
                )
                VerticalSpacer(size = SpacingLarge)
                if (pass.passType == PassType.SEASON || pass.hasBenefitsToShow) {
                    PassBenefitsRow(
                        expiryDate = pass.expiryDate.orEmpty(),
                        onBenefitsClick = {
                            onPassBenefitsClick(pass.folioId)
                        },
                    )
                } else {
                    VerticalSpacer(size = SpacingLarge)
                }
            },
        )
        EditLicensePlateButton(
            hasSpeedyLogoAccess = true,
            onClick = { onEditLicensePlate(pass.speedyRedeemableId) },
        )
        VerticalSpacer(size = SpacingLarge)
        GoogleWalletButton(modifier = Modifier.clickable { onAddToWallet(pass.folioId) })
        VerticalSpacer(size = SpacingXXXSmall)
    }
}

@Composable
private fun TicketCard(
    ticket: TicketUiModel,
    onTicketDetailsClick: (id: Long) -> Unit,
) {
    Column {
        GamingHousePassCard(
            ownerName = ticket.ownerName,
            footerContent = {
                PassPerforatedDivider(
                    // [SpacingLarge] * 2 because we have [SpacingLarge] at start and end.
                    modifier = Modifier.removeHorizontalPadding(SpacingLarge * 2),
                    includeEdgePerforation = true,
                )
                VerticalSpacer(size = SpacingLarge)
                TicketDetailsRow(
                    time = ticket.time,
                    station = ticket.station,
                    onDetailsClick = {
                        onTicketDetailsClick(ticket.id)
                    },
                )
            },
        )
        VerticalSpacer(size = SpacingLarge)
        GoogleWalletButton(modifier = Modifier.alpha(ALPHA_20))
        VerticalSpacer(size = SpacingXXXSmall)
    }
}

@Composable
private fun MyPassesFilterRow(
    modifier: Modifier = Modifier,
    filters: ImmutableList<MyPassesFilterUiModel>,
    onFilterClick: (MyPassesFilterUiModel) -> Unit,
) {
    val state = rememberScrollState()
    Row(
        modifier = modifier.scrollable(state = state, orientation = Horizontal),
    ) {
        filters.forEach { filter ->
            val bgColor by animateColorAsState(
                targetValue = if (filter.isSelected) ColorPrimary else ColorButtonSecondary,
            )
            PillButton(
                onClick = { onFilterClick(filter) },
                backgroundColor = bgColor,
            ) {
                val textColor by animateColorAsState(
                    targetValue = if (filter.isSelected) White else ColorPrimary,
                )
                SixflagsText.Button(
                    text = filter.text,
                    textColor = textColor,
                )
            }
            HorizontalSpacer(size = SpacingXXXSmall)
        }
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun MyPassesToolbar(
    state: CollapsedToolbarState,
    onNavigationClick: () -> Unit,
    onChatClick: () -> Unit,
) {
    SixflagsCollapsedToolbar(
        modifier = Modifier,
        navigationContent = {
            RoundedIconButton(
                iconRes = R.drawable.ic_menu,
                onClick = onNavigationClick,
            )
        },
        titleContent = {
            SixflagsText.Button(
                text = stringResource(id = R.string.MyPasses_Header_Title),
                textColor = White,
                textAlign = TextAlign.Center,
                textSize = TextSizeMedium,
            )
        },
        actionsContent = {
//            RoundedIconButton(
//                iconRes = R.drawable.ic_chat,
//                onClick = onChatClick,
//            )
        },
        isCollapsed = state.isCollapsed,
    )
}

@Composable
private fun AnimatedPassUpdateTooltip(snackState: SnackState) {
    AnimatedVisibility(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(
                top = StatusBarHeight + SpacingLarge,
                start = SpacingLarge,
                end = SpacingLarge,
            ),
        visible = snackState is Alert,
        enter =
        slideInHorizontally(
            initialOffsetX = { x -> -x },
            animationSpec =
            spring(
                dampingRatio = DampingRatioLowBouncy,
                stiffness = StiffnessMediumLow,
            ),
        ),
        exit = slideOutHorizontally(targetOffsetX = { x -> -x }),
    ) {
        TooltipWidget {
            SixflagsText.Button(
                text = (snackState as? Alert)?.message.orEmpty(),
            )
        }
    }
}

@Composable
private fun PassBenefitsRow(
    expiryDate: String,
    onBenefitsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PaddingScreen),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = CenterVertically,
    ) {
        SixflagsText.Caption(
            text = stringResource(id = R.string.MyPasses_PassContent_ValidUntil, expiryDate),
            textColor = Black,
            textSize = Dimens.TextSizeSmall,
        )
        SixflagsButton.Secondary(
            text = stringResource(id = R.string.MyPasses_PassContent_Action),
            onClick = onBenefitsClick,
        )
    }
}

@Composable
private fun TicketDetailsRow(
    time: String,
    station: String,
    onDetailsClick: () -> Unit,
) {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(vertical = SpacingLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SixflagsText.Body(
            modifier = Modifier.weight(ONE),
            text = stringResource(R.string.MyPasses_TicketContent_Details, time, station),
            textColor = White,
            textSize = Dimens.TextSizeSmall,
        )
        HorizontalSpacer(SpacingXXXSmall)
        SixflagsButton.Alternative(
            text = stringResource(id = R.string.MyPasses_TicketContent_Action),
            onClick = onDetailsClick,
        )
    }
}

@Preview
@Composable
private fun MyPassesToolbar_Preview() {
    MyPassesToolbar(state = CollapsedToolbarState(isCollapsed = true, 200.dp), {}, {})
}

@Preview
@Composable
private fun MyPassesCarousel_Preview() {
    val tickets = immutableListOf(
        TicketUiModel(
            id = 1,
            ownerName = "Andrew Reynolds",
            time = "11:40 - 12:00",
            station = "Fortnight - PC",
        ),
    )

    val passes =
        immutableListOf(
            PassUiModel(
                folioId = "123",
                ownerName = "Ciaran Sloan",
                passName = "2023 Gold Pass",
                mediaNumber = "01234567890123456789",
                expiryDate = "01/01/2024",
                passColor = com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD,
                showUpdatedPill = true,
                hasSpeedyAssociated = true,
                passType = PassType.SEASON,
                dataForms = emptyList(),
                speedyRedeemableId = "5dfhdfhdf",
                isFolioActive = true,
                isExpired = true,
                isUsed = false,
                isNewPass = true,
                hasBenefitsToShow = false,
            ),
        )
    val filters =
        immutableListOf(
            MyPassesFilterUiModel(
                id = PassFilter.ALL,
                text = "All (6)",
                isSelected = true,
            ),
            MyPassesFilterUiModel(
                id = PassFilter.SEASON,
                text = "Season Pass (4)",
                isSelected = false,
            ),
        )
    MyPassesCarousel(
        tickets = tickets,
        passes = passes,
        passFilters = filters,
        onPassFilterClick = {},
        onPassBenefitsClick = {},
        onTicketDetailsClick = {},
        onAddToWallet = {},
        openEditLicensePlates = {},
        selectedGamingReservationId = null,
        shouldShowSpeedy = true,
        hasSpeedyLogoAccess = true,
        onRemovePassClick = {},
    )
}

private const val NO_INDEX = -1
private const val SCROLL_DELAY = 600L
