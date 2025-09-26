package com.sixflags.kmp.core.ui.service

import com.sixflags.kmp.core.ui.model.NotificationDetails
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

interface NotificationMessageParsingService {
    fun parseNotification(payload: String): NotificationDetails
}

internal class RemoteNotificationMessageParsingService(
    private val json: Json,
) : NotificationMessageParsingService {

    override fun parseNotification(payload: String): NotificationDetails {
        return json.decodeFromString(payload)
    }
}
