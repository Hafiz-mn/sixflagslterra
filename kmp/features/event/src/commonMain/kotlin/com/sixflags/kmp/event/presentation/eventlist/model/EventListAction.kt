package com.sixflags.kmp.event.presentation.eventlist.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class EventListAction : ViewAction {

    data object Retry : EventListAction()
}
