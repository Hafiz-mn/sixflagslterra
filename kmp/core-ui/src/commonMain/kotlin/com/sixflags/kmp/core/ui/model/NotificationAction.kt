package com.sixflags.kmp.core.ui.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationAction(
    val name: String = "",
    val requires: String = "",
    val params: Map<String, String>? = null,
)
