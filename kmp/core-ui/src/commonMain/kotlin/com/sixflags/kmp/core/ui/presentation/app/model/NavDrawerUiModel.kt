package com.sixflags.kmp.core.ui.presentation.app.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class NavDrawerUiModel(
    val title: String,
    val icon: NavDrawerItemIcon,
    val destination: NavItemDestination,
    val subItems: List<NavDrawerSubItem>,
)
