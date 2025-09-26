package com.sixflags.android.notifications

import android.app.NotificationManager
import android.graphics.Color
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import com.sixflags.android.core.ui.R

enum class NotificationChannelType(
    val id: String,
    @StringRes val label: Int,
    val importance: NotificationImportance,
    val lightColor: Int? = null,
) {
    FOOD_ORDERING(
        id = "food_ordering",
        label = R.string.Notifications_FoodOrdering_ChannelName,
        importance = NotificationImportance.HIGH,
        lightColor = Color.RED,
    ),
    GENERAL(
        id = "general",
        label = R.string.Notifications_FoodOrdering_ChannelName,
        importance = NotificationImportance.DEFAULT,
    ),
}

enum class NotificationImportance {
    DEFAULT,
    LOW,
    HIGH,
}

val NotificationImportance.value: Int
    @RequiresApi(Build.VERSION_CODES.N)
    get() = when (this) {
        NotificationImportance.DEFAULT -> NotificationManager.IMPORTANCE_DEFAULT
        NotificationImportance.HIGH -> NotificationManager.IMPORTANCE_HIGH
        NotificationImportance.LOW -> NotificationManager.IMPORTANCE_LOW
    }
