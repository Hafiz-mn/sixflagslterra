package com.sixflags.kmp.core.ui.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDetails(
    val message: String = "",
    val action: NotificationAction? = null,
)
