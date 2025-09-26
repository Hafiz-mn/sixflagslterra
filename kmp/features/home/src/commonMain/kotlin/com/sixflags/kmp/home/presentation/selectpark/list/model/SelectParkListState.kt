package com.sixflags.kmp.home.presentation.selectpark.list.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem

@ImmutableModel
data class SelectParkListState internal constructor(
    val inProgress: Boolean,
    val errorMessage: String?,
    val listItems: List<SelectParkItem>,
    val searchText: String,
    val isSearching: Boolean,
    val safariAdventureUrl: String,
    val savannahAdventureUrl: String,
) : ViewState {
    companion object {
        fun initState() = SelectParkListState(
            inProgress = false,
            errorMessage = null,
            listItems = emptyList(),
            searchText = "",
            isSearching = false,
            safariAdventureUrl = "",
            savannahAdventureUrl = "",
        )
    }
}
