package com.sixflags.kmp.home.presentation.awayfrompark.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks

@ImmutableModel
data class ParkUiModel(
    val parkId: Int,
    val name: String,
    val state: String,
    val isOpen: Boolean,
    val openTimeText: String?,
    val locationText: String,
    val showMap: Boolean,
    val latitude: Double,
    val longitude: Double,
    val parkImageUrl: String,
    val isPassAvailable: Boolean,
    val accessibilityLinks: AccessibilityLinks,
)
