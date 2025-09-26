package com.sixflags.android.gaming.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.BackButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.features.gaming.R
import com.sixflags.android.gaming.components.TimeSlotRow
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.BookSelectedTimeSlot
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.UpdateSelectedTimeSlot
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionState

@Composable
fun TimeSlotSelectionScreen(
    viewModel: TimeSlotSelectionViewModel,
    navigateToConfirmationScreen: (Long) -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    LaunchedEffect(state.bookingId) {
        if (state.bookingId != null) {
            navigateToConfirmationScreen(state.bookingId!!)
        }
    }
    TimeSlotSelectionScreenContent(
        state = state,
        navigateBack = navigateBack,
        selectTimeSlot = { viewModel.onViewAction(UpdateSelectedTimeSlot(it)) },
        bookTimeSlot = {
            viewModel.onViewAction(BookSelectedTimeSlot)
        },
    )
}

@Composable
@Suppress("LongMethod")
private fun TimeSlotSelectionScreenContent(
    state: TimeSlotSelectionState,
    navigateBack: () -> Unit,
    selectTimeSlot: (Int) -> Unit,
    bookTimeSlot: () -> Unit,
) {
    val listState = rememberLazyListState()
    Screen(
        backgroundColor = White,
    ) {
        Column(
            modifier = Modifier.padding(
                top = StatusBarHeight + ToolbarHeightCollapsed,
                start = SpacingLarge,
                end = SpacingLarge,
            ),
        ) {
            ContentHeading()

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    bottom = (ButtonHeight * 2) + SpacingXXXXLarge + NavigationBarHeight,
                ),
                state = listState,
            ) {
                if (state.timeSlots.isEmpty() && !state.inProgress) {
                    item { EmptyState() }
                }
                items(state.timeSlots.chunked(2)) { timeSlots ->
                    TimeSlotRow(
                        timeSlots = timeSlots,
                        selectTimeSlot = selectTimeSlot,
                    )
                }
            }
        }
        BackButton(
            navigateBack = navigateBack,
            screenHasHeroImage = false,
            listState = listState,
        )
        BookSlotAction(
            shouldEnableCTA = state.selectedTimeSlot != null,
            inProgress = state.inProgress || state.bookingInProgress,
            bookTimeSlot = bookTimeSlot,
        )
        when (val dialogState = state.dialogState) {
            is MessageWithActions -> {
                AlertDialog(
                    title = {
                        SixflagsText.S5(
                            text = dialogState.title,
                            textAlign = TextAlign.Center,
                            textColor = PrimaryNavyBlue,
                        )
                    },
                    message = {
                        SixflagsText.BodySemiBold(
                            text = dialogState.message,
                            textColor = PrimaryNavyBlue,
                        )
                    },
                    showCloseIcon = false,
                    primaryAction = {
                        SixflagsButton.Primary(
                            modifier = Modifier.fillMaxWidth(),
                            text = stringResource(id = R.string.Action_Okay),
                            onClick = { dialogState.primaryAction() },
                        )
                    },
                    onDismissed = { dialogState.primaryAction() },
                )
            }

            else -> {}
        }
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(top = SpacingXXXLarge),
        verticalArrangement = Center,
        horizontalAlignment = CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_alert),
            contentDescription = null,
            tint = Tertiary,
        )
        VerticalSpacer(size = Dimens.SpacingNormal)
        SixflagsText.H5(
            text = stringResource(id = R.string.General_Error),
            textAlign = TextAlign.Center,
        )
        VerticalSpacer(size = Dimens.SpacingXXXXXSmall)
        SixflagsText.Body(
            text = stringResource(id = R.string.Gaming_Content_EmptyTimeSlots),
            textAlign = TextAlign.Center,
            textColor = Tertiary,
        )
    }
}

@Composable
private fun BoxScope.BookSlotAction(
    shouldEnableCTA: Boolean,
    inProgress: Boolean,
    bookTimeSlot: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .align(BottomCenter)
            .background(White)
            .padding(
                top = SpacingXXXSmall,
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = NavigationBarHeight + SpacingLarge,
            ),
    ) {
        SixflagsButton.Primary(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingLarge),
            text = stringResource(id = R.string.Gaming_BookSlot_CTA),
            isEnabled = shouldEnableCTA,
            onClick = bookTimeSlot,
            isLoading = inProgress,
        )
    }
}

@Composable
private fun ContentHeading() {
    Column(Modifier.padding(vertical = SpacingXXXLarge)) {
        SixflagsText.BodySemiBold(
            text = stringResource(id = R.string.Gaming_BookSlotHeader_Title),
            textColor = Tertiary,
        )
        SixflagsText.H5(
            text = stringResource(id = R.string.Gaming_BookSlotHeader_Subtitle),
            textColor = PrimaryNavyBlue,
        )
        VerticalSpacer(SpacingXXXLarge)
        SixflagsText.S5(
            text = stringResource(id = R.string.Gaming_BookSlotHeader_ChooseTime),
        )
    }
}
