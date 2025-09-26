package com.sixflags.android.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.os.bundleOf
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sixflags.android.MainActivity
import com.sixflags.android.core.ui.R
import com.sixflags.android.extensions.sanitiseUrl
import com.sixflags.android.notifications.NotificationChannelType
import com.sixflags.android.notifications.value
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.FoodOrderNotificationReceived
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkProvider
import com.sixflags.kmp.core.ui.model.NotificationDetails
import com.sixflags.kmp.core.ui.service.NotificationMessageParsingService
import com.sixflags.kmp.core.ui.service.NotificationTokenService
import com.sixflags.kmp.dining.data.FoodOrderData
import com.sixflags.kmp.dining.data.FoodOrderDataProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val KEY_MESSAGE_TITLE = "message"
private const val KEY_MESSAGE_DETAILS = "message_detail"
private const val KEY_ORDER_ID = "order_uuid"

private var messageId: Int = 0

class SixflagsMessagingService : FirebaseMessagingService(), KoinComponent {
    private val foodOrderDataProvider: FoodOrderDataProvider by inject()
    private val notificationService: NotificationTokenService by inject()
    private val notificationParseService: NotificationMessageParsingService by inject()
    private val analyticsHandler: AnalyticsHandler by inject()

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        notificationService.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        if (message.data.containsKey(KEY_MESSAGE_DETAILS)) {
            handleFoodOrderingNotification(message)
        } else {
            handleGenericNotification(message)
        }

        super.onMessageReceived(message)
    }

    private fun handleFoodOrderingNotification(message: RemoteMessage) {
        val title: String = message.data[KEY_MESSAGE_TITLE].orEmpty()
        val details: NotificationDetails? = message.data[KEY_MESSAGE_DETAILS]
            ?.let(notificationParseService::parseNotification)

        val orderId = details?.action?.params?.get(KEY_ORDER_ID)
        var foodOrder: FoodOrderData
        if (orderId != null) {
            foodOrderDataProvider.getFoodOrderData(
                orderId = orderId,
                onSuccess = { foodOrderData ->
                    foodOrder = foodOrderData
                    val deepLink = DeepLinkProvider.createDeepLinkToFoodOrder(
                        parkId = foodOrderData.parkId,
                        restaurantId = foodOrderData.restaurantId,
                        orderId = orderId,
                    )
                    displayFoodOrderingNotification(title, details, deepLink)
                    logFoodOrderNotificationReceived(foodOrderData = foodOrder)
                },
                onFailure = {
                    displayFoodOrderingNotification(title, details)
                },
            )
        } else {
            displayFoodOrderingNotification(title, details)
        }
    }

    private fun handleGenericNotification(message: RemoteMessage) {
        val notificationInfo = message.notification
        val notificationUrl = message.data[NOTIFICATION_URL]?.sanitiseUrl()

        if (notificationInfo != null) {
            val pendingIntent = createPendingIntent(extras = bundleOf(NOTIFICATION_URL to notificationUrl))

            val notification = NotificationCompat.Builder(this, NotificationChannelType.GENERAL.id)
                .setContentTitle(notificationInfo.title)
                .setContentText(notificationInfo.body)
                .setSmallIcon(R.drawable.ic_notification_default)
                .setShowWhen(true)
                .setAutoCancel(true)
                .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
                .setContentIntent(pendingIntent)
                .build()

            displayNotification(
                channelType = NotificationChannelType.GENERAL,
                notification = notification,
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun displayFoodOrderingNotification(
        title: String,
        details: NotificationDetails?,
        deepLink: String? = null,
    ) {
        val pendingIntent = createPendingIntent(extras = bundleOf(FOOD_ORDER_DEEPLINK to deepLink))
        val notification = NotificationCompat.Builder(this, NotificationChannelType.FOOD_ORDERING.id)
            .setContentTitle(title)
            .setContentText(details?.message.orEmpty())
            .setSmallIcon(R.drawable.ic_notification_food_ordering)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
            .setContentIntent(pendingIntent)
            .build()

        displayNotification(
            channelType = NotificationChannelType.FOOD_ORDERING,
            notification = notification,
        )
    }

    @SuppressLint("MissingPermission")
    private fun displayNotification(
        channelType: NotificationChannelType,
        notification: Notification,
    ) {
        val notificationManagerCompat = NotificationManagerCompat.from(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManagerCompat.createNotificationChannel(channelType)
        }

        notificationManagerCompat.notify(messageId, notification)

        messageId = messageId++
    }

    private fun createPendingIntent(extras: Bundle? = null): PendingIntent {
        val intent = Intent(
            this,
            MainActivity::class.java,
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            extras?.let(::putExtras)
        }

        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun NotificationManagerCompat.createNotificationChannel(channelType: NotificationChannelType) {
        val channel =
            NotificationChannel(
                channelType.id,
                getString(channelType.label),
                channelType.importance.value,
            )

        channel.setShowBadge(true)

        channelType.lightColor?.let { lightColor ->
            channel.enableLights(true)
            channel.lightColor = lightColor
        }

        createNotificationChannel(channel)
    }

    private fun logFoodOrderNotificationReceived(foodOrderData: FoodOrderData) {
        analyticsHandler.logEvent(
            FoodOrderNotificationReceived(
                foodCount = foodOrderData.foodCount,
                restaurantId = foodOrderData.restaurantId,
                restaurantName = foodOrderData.restaurantName,
                restaurantCuisines = foodOrderData.restaurantCuisines,
                hasDiningPass = foodOrderData.hasDiningPass,
                totalPrice = foodOrderData.totalPrice,
                orderId = foodOrderData.orderId,
                status = foodOrderData.status,
            ),
        )
    }

    companion object {
        const val FOOD_ORDER_DEEPLINK = "SixFlags:FoodOrderDeepLink"
        const val NOTIFICATION_URL = "webpageURL"
    }
}
