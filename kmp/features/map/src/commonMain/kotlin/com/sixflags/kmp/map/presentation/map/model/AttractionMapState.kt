package com.sixflags.kmp.map.presentation.map.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * Created by SixFlags on 27 August, 2025.
 * Copyright ©2025 SixFlags. All rights reserved.
 */
@ImmutableModel
data class AttractionMapState internal constructor(
    val mapUrl: String,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isWayFindingActive: Boolean = false,
    val isUserInPark: Boolean = false,
) : ViewState {

    companion object {
        fun initState() = AttractionMapState(
            mapUrl = "",
            isLoading = false,
            error = null,
            isWayFindingActive = false,
            isUserInPark = false,
        )
    }
}
