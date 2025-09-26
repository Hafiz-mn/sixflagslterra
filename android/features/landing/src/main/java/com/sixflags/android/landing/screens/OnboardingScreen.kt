package com.sixflags.android.landing.screens

import android.annotation.SuppressLint
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.TIRAMISU
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceEvenly
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec.RawRes
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixFlagsHorizontalPagerIndicator
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_20
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.lerp
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.rememberLocationPermissionState
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.OnboardingButtonWidth
import com.sixflags.android.core.ui.theme.Dimens.OnboardingDescriptionTopMargin
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.LightGray
import com.sixflags.android.features.auth.R
import com.sixflags.kmp.auth.domain.onboarding.model.StepType
import com.sixflags.kmp.auth.domain.onboarding.model.StepType.AWARENESS
import com.sixflags.kmp.auth.domain.onboarding.model.StepType.NAVIGATION
import com.sixflags.kmp.auth.domain.onboarding.model.StepType.PERSONALIZATION
import com.sixflags.kmp.auth.domain.onboarding.model.ValuePropStep
import com.sixflags.kmp.auth.presentation.onboarding.OnboardingViewModel
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.Continue
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.LocationPermComplete
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.NotificationPermComplete
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.SystemEvents.NotificationApproved
import com.sixflags.kmp.core.ui.analytics.events.SystemEvents.NotificationDenied
import com.sixflags.kmp.utils.UiTags.Onboarding.CONTINUE_CTA
import com.sixflags.kmp.utils.UiTags.Onboarding.ONBOARDING_TITLE
import kotlin.math.absoluteValue

@SuppressLint("InlinedApi")
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OnboardingScreen(
    analyticsHandler: AnalyticsHandler,
    viewModel: OnboardingViewModel,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)

    val notificationPermissionState = rememberPermissionState(
        permission = android.Manifest.permission.POST_NOTIFICATIONS,
    ) { isGranted ->
        when (isGranted) {
            true -> analyticsHandler.logEvent(NotificationApproved)
            false -> analyticsHandler.logEvent(NotificationDenied)
        }
        // We aren't particularly interested in the response here, but once the permission
        // has been responded to, we move to the next step.
        viewModel.onViewAction(NotificationPermComplete)
    }

    val locationPermState by rememberLocationPermissionState(
        screenName = SCREEN_NAME,
    ) {
        // Regardless of the user's response the Location permissions,
        // we finish onboarding for them and navigate them to the next
        // appropriate screen
        viewModel.onViewAction(LocationPermComplete)
    }

    LaunchedEffect(state.shouldRequestLocationPerms) {
        if (state.shouldRequestLocationPerms) {
            locationPermState.launchRequest()
        }
    }

    LaunchedEffect(state.shouldRequestNotificationPerms) {
        if (state.shouldRequestNotificationPerms) {
            if (SDK_INT >= TIRAMISU) {
                notificationPermissionState.launchPermissionRequest()
            } else {
                analyticsHandler.logEvent(NotificationApproved)
                viewModel.onViewAction(NotificationPermComplete)
            }
        }
    }

    if (state.valuePropSteps.isNotEmpty()) {
        OnboardingScreenContent(
            valueProps = state.valuePropSteps.toImmutableList(),
            currentPageIndex = state.currentValuePropIndex,
            onContinue = {
                viewModel.onViewAction(Continue)
            },
            isLoading = state.inProgress,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OnboardingScreenContent(
    currentPageIndex: Int,
    valueProps: ImmutableList<ValuePropStep>,
    onContinue: () -> Unit,
    isLoading: Boolean,
) {
    val pagerState = rememberPagerState { valueProps.size }

    LaunchedEffect(key1 = currentPageIndex) {
        pagerState.animateScrollToPage(page = currentPageIndex)
    }

    Screen(backgroundColor = White) {
        Column(
            horizontalAlignment = CenterHorizontally,
            modifier = Modifier.systemBarsPadding(),
        ) {
            HorizontalPager(
                modifier = Modifier.weight(ONE),
                state = pagerState,
                userScrollEnabled = false,
            ) { pageNumber ->
                val step = valueProps[pageNumber]
                ValueProp(
                    valuePropType = step.type,
                    valuePropCaption = step.caption,
                    valuePropTitle = step.title,
                    valuePropDescription = step.description,
                    pagerState = pagerState,
                    startAnimation = pagerState.currentPage == pageNumber,
                )
            }
            Column(
                horizontalAlignment = CenterHorizontally,
                verticalArrangement = SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = SpacingXLarge),
            ) {
                SixFlagsHorizontalPagerIndicator(
                    indicatorCount = valueProps.size,
                    pagerState = pagerState,
                )
                VerticalSpacer(size = SpacingLarge)
                SixflagsButton.Primary(
                    modifier = Modifier
                        .tag(CONTINUE_CTA)
                        .width(OnboardingButtonWidth),
                    onClick = onContinue,
                    text = stringResource(id = R.string.Action_Continue),
                    isLoading = isLoading,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ValueProp(
    pagerState: PagerState,
    valuePropType: StepType,
    valuePropCaption: String,
    valuePropTitle: String,
    valuePropDescription: String,
    startAnimation: Boolean,
) {
    Column(
        horizontalAlignment = CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = SpacingLarge)
            .background(White),
    ) {
        ScalingHeroGraphic(
            pagerState = pagerState,
            lottieRes = getOnboardingLottieRes(stepType = valuePropType),
            startAnimation = startAnimation,
        )

        Filler()

        SixflagsText.H6(
            text = valuePropCaption.uppercase(),
            textAlign = TextAlign.Center,
            letterSpacing = LetterSpacingTwentyPercent,
        )

        VerticalSpacer(size = SpacingMedium)

        SixflagsText.H4(
            modifier = Modifier.tag(ONBOARDING_TITLE),
            text = valuePropTitle,
            textAlign = TextAlign.Center,
        )

        VerticalSpacer(size = OnboardingDescriptionTopMargin)

        SixflagsText.BodySemiBold(
            text = valuePropDescription,
            textAlign = TextAlign.Center,
            textColor = LightGray,
        )

        VerticalSpacer(size = SpacingXXXXLarge)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScalingHeroGraphic(
    pagerState: PagerState,
    lottieRes: Int,
    startAnimation: Boolean,
) {
    val composition by rememberLottieComposition(spec = RawRes(lottieRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        restartOnPlay = false,
        isPlaying = startAnimation,
    )
    LottieAnimation(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ONE)
            .padding(SpacingLarge)
            .graphicsLayer {
                val pageOffset = pagerState.currentPageOffsetFraction.absoluteValue

                // Animate scale between 20% and 100%
                lerp(
                    start = PERCENT_20,
                    stop = ONE,
                    fraction = ONE - pageOffset.coerceIn(ZERO, ONE),
                ).also { scale ->
                    scaleX = scale
                    scaleY = scale
                }

                // Animate alpha between 50% and 100%
                alpha = lerp(
                    start = PERCENT_50,
                    stop = ONE,
                    fraction = ONE - pageOffset.coerceIn(ZERO, ONE),
                )
            },
        composition = composition,
        progress = { progress },
    )
}

@androidx.annotation.RawRes
private fun getOnboardingLottieRes(stepType: StepType): Int {
    return when (stepType) {
        NAVIGATION -> R.raw.onboarding_step1
        AWARENESS -> R.raw.onboarding_step2
        PERSONALIZATION -> R.raw.onboarding_step3
    }
}

private const val SCREEN_NAME = "Onboarding Screen"
