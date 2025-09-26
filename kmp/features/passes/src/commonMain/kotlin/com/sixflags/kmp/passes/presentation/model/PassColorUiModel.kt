package com.sixflags.kmp.passes.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCName

// Todo: Fix two PassColorUiModel classes this & another com.sixflags.kmp.core.ui.model.PassColorUiModel
@OptIn(ExperimentalObjCName::class)
@ObjCName(name = "PassCardPassColorUiModel")
@ImmutableModel
enum class PassColorUiModel {
    GOLD,
    PLATINUM,
    DIAMOND,
    RED,
    GROUP,
    OTHER,
    SPEEDY,
    FRIGHT_FEST,
}
