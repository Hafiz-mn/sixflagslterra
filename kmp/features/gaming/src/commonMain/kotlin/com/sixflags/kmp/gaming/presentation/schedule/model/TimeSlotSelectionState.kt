package com.sixflags.kmp.gaming.presentation.schedule.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class TimeSlotSelectionState(
    val inProgress: Boolean,
    val bookingInProgress: Boolean,
    val errorMessage: String?,
    val parkId: Int,
    val timeSlots: List<TimeSlotUiModel>,
    val dialogState: DialogState,
    val bookingId: Long?,
) : ViewState {

    val selectedTimeSlot: TimeSlotUiModel? = timeSlots
        .firstOrNull { it.isSelected }

    companion object {
        fun initState() = TimeSlotSelectionState(
            inProgress = false,
            bookingInProgress = false,
            errorMessage = null,
            parkId = 0,
            timeSlots = emptyList(),
            dialogState = DialogState.None,
            bookingId = null,
        )
    }
}
