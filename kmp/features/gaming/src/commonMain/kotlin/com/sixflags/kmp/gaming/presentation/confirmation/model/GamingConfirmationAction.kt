package com.sixflags.kmp.gaming.presentation.confirmation.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class GamingConfirmationAction : ViewAction {

    data object SelectGamingReservation : GamingConfirmationAction()
}
