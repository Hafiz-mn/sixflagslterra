package com.sixflags.android.landing.screens

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
import com.google.android.play.core.install.model.UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
import com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.SPLASH_ANIMATION_DURATION
import com.sixflags.android.core.ui.core.UiConstants.SPLASH_OVERSHOOT_TENSION
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.BlackBackground
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.LogoHorizontalPadding
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.features.auth.R
import com.sixflags.kmp.auth.presentation.splash.SplashLoadingViewModel
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction.Retry
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction.SkipAppUpdate
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity

/**
 * Created by dara on 06/02/2023.
 */
@Composable
fun SplashScreen(
    viewModel: SplashLoadingViewModel,
) {
    setStatusBarColors(isDarkIcons = false)

    val activity = LocalActivity.current
    val appUpdateManager = remember { AppUpdateManagerFactory.create(activity) }
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)

    var showAppUpdateDialog by remember { mutableStateOf(false) }
    var launchAppUpdateFlow by remember { mutableStateOf(false) }

    LaunchedEffect(state.attemptForcedAppUpdate) {
        if (state.attemptForcedAppUpdate) {
            checkForAppUpdate(
                appUpdateManager = appUpdateManager,
                onUpdateFound = {
                    showAppUpdateDialog = true
                },
                onUpdateNotFound = {
                    viewModel.onViewAction(SkipAppUpdate)
                },
            )
        }
    }

    LaunchedEffect(launchAppUpdateFlow) {
        if (launchAppUpdateFlow) {
            performAppUpdate(
                activity = activity,
                appUpdateManager = appUpdateManager,
            )
            launchAppUpdateFlow = false
        }
    }

    Screen {
        SplashScreenContent()

        if (showAppUpdateDialog) {
            AppUpdateDialog(
                onUpdateClick = {
                    launchAppUpdateFlow = true
                },
            )
        }

        if (state.error != null) {
            ErrorTooltip(
                modifier = Modifier
                    .align(BottomCenter)
                    .padding(
                        bottom = BottomNavigationHeight + SpacingLarge,
                        start = SpacingLarge,
                        end = SpacingLarge,
                    ),
                text = state.error.orEmpty(),
                onRetry = {
                    viewModel.onViewAction(Retry)
                },
            )
        }
    }
}

@Composable
private fun SplashScreenContent() {
    val scale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = ONE,
            animationSpec = tween(
                durationMillis = SPLASH_ANIMATION_DURATION,
                easing = {
                    OvershootInterpolator(SPLASH_OVERSHOOT_TENSION).getInterpolation(it)
                },
            ),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PrimaryNavyBlue,
                        BlackBackground,
                    ),
                ),
            )
            .padding(horizontal = LogoHorizontalPadding),
    ) {
        Image(
            modifier = Modifier.scale(scale.value),
            painter = painterResource(id = R.drawable.splash_logo),
            contentDescription = stringResource(id = R.string.ContentDesc_Logo),
        )
    }
}

@Composable
private fun AppUpdateDialog(
    onUpdateClick: () -> Unit,
) {
    AlertDialog(
        showCloseIcon = false,
        title = {
            SixflagsText.H5(
                text = stringResource(id = R.string.General_UpdateRequired_Title),
                textColor = PrimaryNavyBlue,
            )
        },
        message = {
            SixflagsText.Body(
                text = stringResource(id = R.string.General_UpdateRequired_Message),
                textColor = PrimaryNavyBlue,
            )
        },
        primaryAction = {
            SixflagsButton.Primary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.Action_Update),
                onClick = onUpdateClick,
            )
        },
    )
}

private fun checkForAppUpdate(
    appUpdateManager: AppUpdateManager,
    onUpdateFound: () -> Unit,
    onUpdateNotFound: () -> Unit,
) {
    val appUpdateInfoTask = appUpdateManager.appUpdateInfo

    appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
        with(appUpdateInfo) {
            if (updateAvailability() == UPDATE_AVAILABLE ||
                updateAvailability() == DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                onUpdateFound()
            } else {
                onUpdateNotFound()
            }
        }
    }.addOnFailureListener {
        onUpdateNotFound()
    }
}

private fun performAppUpdate(
    activity: FragmentActivity,
    appUpdateManager: AppUpdateManager,
) {
    val appUpdateInfoTask = appUpdateManager.appUpdateInfo

    appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
        appUpdateManager.startUpdateFlowForResult(
            appUpdateInfo,
            activity,
            AppUpdateOptions.newBuilder(IMMEDIATE).build(),
            APP_UPDATE_REQUEST_CODE,
        )
    }
}

private const val APP_UPDATE_REQUEST_CODE = 1
