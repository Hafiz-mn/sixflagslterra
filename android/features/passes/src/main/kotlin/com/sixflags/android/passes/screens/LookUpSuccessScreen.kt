package com.sixflags.android.passes.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.passes.components.AddPassSuccessWidget
import com.sixflags.android.passes.components.LookUpPassNavHeader
import com.sixflags.kmp.passes.presentation.success.LookUpSuccessViewModel
import com.sixflags.kmp.passes.presentation.success.model.LookUpSuccessAction.ContinueToPark
import com.sixflags.kmp.passes.presentation.success.model.LookUpSuccessState

@Composable
fun LookUpSuccessScreen(
    viewModel: LookUpSuccessViewModel,
    addAnotherPass: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    LookUpSuccessScreenContent(
        state = state,
        addAnotherPass = addAnotherPass,
        continueToPark = { viewModel.onViewAction(ContinueToPark) },
        exitPassLookup = exitPassLookup,
    )
}

@Composable
private fun LookUpSuccessScreenContent(
    state: LookUpSuccessState,
    addAnotherPass: () -> Unit,
    continueToPark: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .padding(
                start = PaddingScreen,
                top = StatusBarHeight + SpacingXXSmall,
                end = PaddingScreen,
                bottom = NavigationBarHeight + SpacingXXXSmall,
            ),
    ) {
        LookUpPassNavHeader(exitPassLookup = exitPassLookup)
        VerticalSpacer(size = SpacingXXXLarge)
        AddPassSuccessWidget(
            successTitle = state.titleText,
            successSubtitle = state.subtitleText,
            onAddClicked = addAnotherPass,
            onContinueToParkClicked = continueToPark,
        )
    }
}

@Preview
@Composable
private fun LookupPassSuccessScreenContent_Preview() {
    LookUpSuccessScreenContent(
        state = LookUpSuccessState.initState(),
        addAnotherPass = {},
        continueToPark = {},
        exitPassLookup = {},
    )
}
