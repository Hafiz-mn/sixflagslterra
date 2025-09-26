package com.sixflags.kmp.gaming.presentation.schedule.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class TimeSlotSelectionAction : ViewAction {
    data class UpdateSelectedTimeSlot(
        val timeSlotId: Int,
    ) : TimeSlotSelectionAction()

    data object BookSelectedTimeSlot : TimeSlotSelectionAction()

    data object Retry : TimeSlotSelectionAction()
}
