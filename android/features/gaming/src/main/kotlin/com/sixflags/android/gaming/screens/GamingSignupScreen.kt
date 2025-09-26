package com.sixflags.android.gaming.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.HeroLazyColumn
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.GAMING_HERO_ASPECT_RATIO
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.share.ShareHelper
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.features.gaming.R
import com.sixflags.android.gaming.components.GameSelectionCarousel
import com.sixflags.android.gaming.components.PassSelectionWidget
import com.sixflags.android.gaming.components.PlayerDetailsWidget
import com.sixflags.android.gaming.components.SignupHeaderWidget
import com.sixflags.android.gaming.components.SponsorBannerWidget
import com.sixflags.android.gaming.components.SweepstakesWidget
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel.Companion.GAMING_RULES_URL
import com.sixflags.kmp.gaming.presentation.signup.model.GameUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.Continue
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.EnterSweepstakes
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.FieldValueChanged
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ResetNavigationState
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ToggleAcceptedSweepstakesTerms
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedGame
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedPass
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.GameSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.HeaderComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PassSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation.None
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation.SlotSelection
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupState
import com.sixflags.kmp.gaming.presentation.signup.model.PassUiModel
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON

@Composable
fun GamingSignupScreen(
    viewModel: GamingSignupViewModel,
    navigateToSlotSelection: (SlotSelection) -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    LaunchedEffect(state.navigationState) {
        when (val navState = state.navigationState) {
            is SlotSelection -> {
                viewModel.onViewAction(ResetNavigationState)
                navigateToSlotSelection(navState)
            }

            None -> {}
        }
    }
    GamingSignupScreenContent(
        state = state,
        onPassSelected = { viewModel.onViewAction(UpdateSelectedPass(it)) },
        onFieldChange = { id, value -> viewModel.onViewAction(FieldValueChanged(id, value)) },
        onGameSelected = { viewModel.onViewAction(UpdateSelectedGame(it.type)) },
        onAcceptTermsClick = { viewModel.onViewAction(ToggleAcceptedSweepstakesTerms) },
        enterSweepStakes = { viewModel.onViewAction(EnterSweepstakes) },
        onContinue = { viewModel.onViewAction(Continue) },
        navigateBack = navigateBack,
    )
    when (val dialogState = state.dialogState) {
        is MessageWithActions -> {
            AlertDialog(
                title = { SixflagsText.S5(text = dialogState.title) },
                message = { SixflagsText.Body(text = dialogState.message) },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(id = R.string.Action_OK),
                        onClick = { dialogState.primaryAction() },
                    )
                },
            )
        }

        else -> {}
    }
}

@Composable
private fun GamingSignupScreenContent(
    state: GamingSignupState,
    onPassSelected: (PassUiModel) -> Unit,
    onFieldChange: (GamingSignupInputId, String) -> Unit,
    onGameSelected: (GameUiModel) -> Unit,
    onAcceptTermsClick: () -> Unit,
    enterSweepStakes: () -> Unit,
    onContinue: () -> Unit,
    navigateBack: () -> Unit,
) {
    var shareTapped by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    ObserveLifecycleEvents(
        onResume = {
            shareTapped = false
        },
    )

    Screen {
        GamingSignupListContent(
            listState = listState,
            state = state,
            onPassSelected = onPassSelected,
            onFieldChange = onFieldChange,
            onGameSelected = onGameSelected,
            onAcceptTermsClick = onAcceptTermsClick,
            enterSweepStakes = enterSweepStakes,
            onContinue = onContinue,
        )
        ToolbarActionsRow(
            modifier = Modifier
                .padding(
                    top = StatusBarHeight + SpacingNormal,
                    start = SpacingXSmall,
                    end = SpacingXSmall,
                )
                .align(TopCenter),
            listState = listState,
            shareUrl = state.shareUrl,
            onShareClick = {
                if (!shareTapped) {
                    context.startActivity(ShareHelper().createShareIntent(state.shareUrl))
                    shareTapped = true
                }
            },
            navigateBack = navigateBack,
        )
    }
}

@Composable
fun GamingSignupListContent(
    listState: LazyListState,
    state: GamingSignupState,
    onPassSelected: (PassUiModel) -> Unit,
    onFieldChange: (GamingSignupInputId, String) -> Unit,
    onGameSelected: (GameUiModel) -> Unit,
    onAcceptTermsClick: () -> Unit,
    enterSweepStakes: () -> Unit,
    onContinue: () -> Unit,
) {
    val context = LocalContext.current
    HeroLazyColumn(
        listState = listState,
        hero = { modifier -> HeroImage(modifier) },
    ) {
        item { SponsorBannerWidget() }
        items(state.content) { uiModel ->
            when (uiModel) {
                is HeaderComponent -> {
                    SignupHeaderWidget(uiModel = uiModel)
                }

                is PassSelectionComponent -> {
                    PassSelectionWidget(
                        uiModel = uiModel,
                        onSelected = onPassSelected,
                    )
                }

                is PlayerDetailsComponent -> {
                    PlayerDetailsWidget(
                        uiModel = uiModel,
                        onFieldChange = onFieldChange,
                    )
                }

                is GameSelectionComponent -> {
                    GameSelectionCarousel(
                        uiModel = uiModel,
                        onGameSelected = onGameSelected,
                    )
                }

                is SweepstakesComponent -> {
                    SweepstakesWidget(
                        uiModel = uiModel,
                        inProgress = state.registrationInProgress,
                        isError = state.shouldDisplaySweepstakesError,
                        shouldDisableCTA = state.shouldDisableCTAs,
                        onAcceptTermsClick = onAcceptTermsClick,
                        onEnterClick = enterSweepStakes,
                        onRulesClick = { context.launchUrl(GAMING_RULES_URL) },
                    )
                }
            }
        }
        item {
            ContinueButton(
                isLoading = state.inProgress,
                onClick = onContinue,
                isEnabled = !state.registrationInProgress && !state.shouldDisableCTAs,
                isError = state.shouldDisplayContinueError,
            )
        }
    }
}

@Composable
private fun ToolbarActionsRow(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    shareUrl: String,
    onShareClick: () -> Unit,
    navigateBack: () -> Unit,
) {
    val scrollOffset = Dimens.RideDetailScrollOffset.toPx()
    val darkStatusAndActionIcons by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > scrollOffset ||
                listState.firstVisibleItemIndex > ZERO
        }
    }

    setStatusBarColors(isDarkIcons = darkStatusAndActionIcons)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = CenterVertically,
        horizontalArrangement = SpaceBetween,
    ) {
        RoundedIconButton(
            modifier = Modifier.tag(BACK_BUTTON),
            iconRes = R.drawable.ic_back,
            onClick = navigateBack,
            backgroundColor = if (darkStatusAndActionIcons) ColorPrimary else White,
            iconTint = if (darkStatusAndActionIcons) White else ColorPrimary,
        )
        AnimatedVisibility(
            visible = !darkStatusAndActionIcons && shareUrl.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            RoundedIconButton(
                iconRes = R.drawable.ic_share,
                onClick = onShareClick,
                backgroundColor = White,
                iconTint = ColorPrimary,
            )
        }
    }
}

@Composable
private fun ContinueButton(
    modifier: Modifier = Modifier,
    isError: Boolean,
    isLoading: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .background(White)
            .padding(
                bottom = NavigationBarHeight + SpacingNormal,
                start = SpacingLarge,
                end = SpacingLarge,
            )
            .animateContentSize(),
    ) {
        if (isError) {
            ErrorTooltip(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.Gaming_Error_InputMissing),
                onRetry = null,
            )
            VerticalSpacer(size = SpacingNormal)
        }
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.Action_Continue),
            isLoading = isLoading,
            onClick = onClick,
            isEnabled = isEnabled,
        )
    }
}

@Composable
private fun HeroImage(
    modifier: Modifier = Modifier,
) {
    Image(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(GAMING_HERO_ASPECT_RATIO),
        painter = painterResource(id = R.drawable.img_gaming_house),
        contentDescription = null,
        contentScale = Crop,
    )
}
