package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCName

@OptIn(ExperimentalObjCName::class)
@ObjCName(name = "GamingPassUiModel")
@ImmutableModel
data class PassUiModel(
    val mediaNumber: String,
    val firstName: String,
    val lastName: String,
    val isSelected: Boolean,
)
