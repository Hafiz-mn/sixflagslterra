package com.sixflags.kmp.core.ui.presentation.app.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class AppAction : ViewAction {

    data class ShowParkHome(val parkId: Int) : AppAction()

    data object ShowAwayFromPark : AppAction()
}
