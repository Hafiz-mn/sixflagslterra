package com.sixflags.kmp.core.ui.presentation.core.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.DeviceLanguageUIModel

@ImmutableModel
data class AddOnUiModel(
    val type: AddOnTypeUiModel,
    val url: String,
    val hasSpeedyMouseAccess: Boolean = false,
    val deviceLanguage: DeviceLanguageUIModel? = null,
)
