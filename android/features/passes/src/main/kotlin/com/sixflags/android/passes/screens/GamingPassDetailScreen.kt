package com.sixflags.android.passes.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.End
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeH6
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.passes.components.GamingHousePassCard
import com.sixflags.kmp.core.ui.presentation.gaming.model.GamingInfoUiModel
import com.sixflags.kmp.passes.presentation.gaming.GamingPassDetailViewModel
import com.sixflags.kmp.passes.presentation.gaming.model.GamingPassDetailAction.CancelPass
import com.sixflags.kmp.passes.presentation.gaming.model.GamingPassDetailState

@Composable
fun GamingPassDetailScreen(
    viewModel: GamingPassDetailViewModel,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    var showConfirmCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            navigateBack()
        }
    }

    GamingPassDetailScreenContent(
        toggleCancelDialog = { showConfirmCancelDialog = it },
        cancelSlot = {
            showConfirmCancelDialog = false
            viewModel.onViewAction(CancelPass)
        },
        closeTicket = navigateBack,
        state = state,
        showConfirmCancelDialog = showConfirmCancelDialog,
        isLoading = state.inProgress,
    )
}

@Composable
private fun GamingPassDetailScreenContent(
    state: GamingPassDetailState,
    showConfirmCancelDialog: Boolean,
    isLoading: Boolean,
    toggleCancelDialog: (Boolean) -> Unit,
    cancelSlot: () -> Unit,
    closeTicket: () -> Unit,
) {
    Screen(isLoading = isLoading) {
        LazyColumn(
            contentPadding = PaddingValues(
                top = StatusBarHeight + SpacingNormal,
                bottom = NavigationBarHeight,
            ),
        ) {
            item {
                GamingHousePassCard(
                    ownerName = state.passHolderName,
                    footerContent = {},
                )
            }
            item { TicketDetailsWidget(gameInfoItems = state.reservationInfo.toImmutableList()) }
            item { VerticalSpacer(OneDp) }
            item { TicketDetailAction(displayCancelDialog = { toggleCancelDialog(true) }) }
        }

        RoundedIconButton(
            modifier = Modifier
                .align(TopEnd)
                .padding(top = StatusBarHeight + SpacingNormal + SpacingLarge, end = SpacingLarge),
            backgroundColor = White,
            iconRes = R.drawable.ic_close,
            iconTint = ColorPrimary,
            onClick = closeTicket,
        )

        if (showConfirmCancelDialog) {
            CancelConfirmationDialog(
                cancelSlot = cancelSlot,
                hideDialog = { toggleCancelDialog(false) },
            )
        }
    }
}

@Composable
private fun TicketDetailsWidget(
    gameInfoItems: ImmutableList<GamingInfoUiModel>,
) {
    ContentWidget(
        roundedTopCorners = true,
        roundedBottomCorners = true,
    ) {
        SixflagsText.H5(
            modifier = Modifier.align(CenterHorizontally),
            text = stringResource(id = R.string.Gaming_TicketDetails_Title).uppercase(),
            textSize = TextSizeH6,
            textColor = ColorPrimary,
        )
        VerticalSpacer(SpacingNormal)
        gameInfoItems.forEachIndexed { index, info ->
            TicketDetailRow(
                title = info.label,
                ticketInfo = info.value,
                tag = info.valueUiTag,
            )
            if (index != gameInfoItems.lastIndex) {
                ColumnDivider()
            }
        }
        VerticalSpacer(SpacingXXXLarge)
        SixflagsText.Body(
            modifier = Modifier.padding(SpacingLarge),
            text = stringResource(id = R.string.Gaming_TicketDetails_Instruction),
            textColor = ColorPrimary,
        )
    }
}

@Composable
private fun TicketDetailRow(
    title: String,
    ticketInfo: String,
    tag: String,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = SpacingLarge),
    ) {
        Row(
            horizontalArrangement = SpaceBetween,
            modifier = Modifier
                .padding(vertical = SpacingLarge)
                .fillMaxWidth(),
        ) {
            SixflagsText.Body(
                text = title,
                textColor = ColorPrimary,
            )
            HorizontalSpacer(size = SpacingNormal)
            SixflagsText.Body(
                modifier = Modifier.tag(tag),
                text = ticketInfo,
                textColor = ColorPrimary,
                textAlign = End,
            )
        }
    }
}

@Composable
private fun TicketDetailAction(
    displayCancelDialog: () -> Unit,
) {
    Column {
        ContentWrapper(roundedTopCorners = true)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(White)
                .clickable(onClick = displayCancelDialog)
                .padding(vertical = SpacingLarge),
            horizontalArrangement = Center,
            verticalAlignment = CenterVertically,
        ) {
            Image(painter = painterResource(id = R.drawable.ic_delete), contentDescription = null)
            SixflagsText.Button(
                modifier = Modifier.padding(start = SpacingNormal),
                text = stringResource(id = R.string.Gaming_TicketDetails_CancelSlot),
                textColor = PrimaryRed,
            )
        }
        ContentWrapper(roundedBottomCorners = true)
    }
}

@Composable
private fun CancelConfirmationDialog(
    cancelSlot: () -> Unit,
    hideDialog: () -> Unit,
) {
    AlertDialog(
        title = {
            SixflagsText.S5(
                modifier = Modifier.padding(vertical = SpacingNormal),
                text = stringResource(R.string.Gaming_CancelSlot_Message),
                textColor = PrimaryNavyBlue,
            )
        },
        primaryAction = {
            SixflagsButton.Primary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.Gaming_CancelSlot_Confirm),
                onClick = cancelSlot,
            )
        },
        secondaryAction = {
            SixflagsButton.Secondary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.Gaming_CancelSlot_KeepSlot),
                onClick = hideDialog,
            )
        },
        onDismissed = hideDialog,
    )
}
