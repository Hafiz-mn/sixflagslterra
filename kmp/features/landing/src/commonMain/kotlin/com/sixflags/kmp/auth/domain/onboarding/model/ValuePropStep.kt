package com.sixflags.kmp.auth.domain.onboarding.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class ValuePropStep internal constructor(
    val type: StepType,
    val caption: String,
    val title: String,
    val description: String,
)
