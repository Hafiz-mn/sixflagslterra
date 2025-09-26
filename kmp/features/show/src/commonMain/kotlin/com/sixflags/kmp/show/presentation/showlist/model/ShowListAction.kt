package com.sixflags.kmp.show.presentation.showlist.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel

sealed class ShowListAction : ViewAction {

    data class SelectShowTypeFilter(val type: ShowTypeUiModel?) : ShowListAction()

    data object Retry : ShowListAction()
}
