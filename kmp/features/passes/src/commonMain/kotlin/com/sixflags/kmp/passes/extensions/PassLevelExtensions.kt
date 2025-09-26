package com.sixflags.kmp.passes.extensions

import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.ui.model.PassColorUiModel

internal fun PassLevel.toPassColorUiModel(): PassColorUiModel {
    return when (this) {
        PassLevel.GOLD -> PassColorUiModel.GOLD
        PassLevel.PLATINUM -> PassColorUiModel.PLATINUM
        PassLevel.DIAMOND -> PassColorUiModel.DIAMOND
        PassLevel.SPEEDY -> PassColorUiModel.SPEEDY
        PassLevel.DINING -> PassColorUiModel.DINING
        PassLevel.FRIGHT_FEST -> PassColorUiModel.FRIGHT_FEST
        PassLevel.PRESTIGE -> PassColorUiModel.PRESTIGE
        PassLevel.SILVER -> PassColorUiModel.SILVER
        PassLevel.LEGACY -> PassColorUiModel.LEGACY
        else -> PassColorUiModel.OTHER
    }
}
