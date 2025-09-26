package com.sixflags.kmp.core.ui.service

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.onSuccess
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.db.dao.TokenDao
import com.sixflags.kmp.core.db.dao.model.VNTokenDbModel
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

interface NotificationTokenService {

    /**
     * Makes a request to the FoodOrdering API to associate this push notification token with the
     * VenueNext anonymous session. If a session does not yet exist, a new one is created and stored
     * securely on the device.
     */
    fun onNewToken(token: String)
}

internal class LocalNotificationTokenService(
    private val foodOrderingApi: FoodOrderingApi,
    private val dispatcherProvider: DispatcherProvider,
    private val tokenDao: TokenDao,
) : NotificationTokenService {

    override fun onNewToken(token: String) {
        CoroutineScope(dispatcherProvider.io()).launch {
            // We need to delay this request to allow the splash screen time to retrieve an auth
            // token. Otherwise if this function makes an API request before an auth token has been
            // resolved by the splash screen, we risk introducing a race condition on iOS as mentioned
            // in the AppViewModel.
            delay(REQUEST_DELAY)
            // Retrieve the existing Venue Next token, if it exists.
            val existingToken = tokenDao.getCurrentToken()
            // Send this Venue Next token along with the Push Notifications token to the API in
            // order to associate this Venue Next user with this device.
            foodOrderingApi.setNotificationsToken(
                notificationToken = token,
                existingVNTokenApiModel = existingToken?.toApiModel(),
            ).onSuccess { tokenApiModel ->
                // If we don't already have a Venue Next token, then save this retrieved
                // VenueNext token to the device.
                if (existingToken == null) {
                    tokenDao.setToken(tokenApiModel.accessToken)
                }
            }
        }
    }
}

private fun VNTokenDbModel.toApiModel(): VNTokenApiModel {
    return VNTokenApiModel(
        accessToken = VNAccessTokenApiModel(
            userId = userId,
            deviceId = deviceId,
            authToken = authToken,
            authTokenSecret = authTokenSecret,
            secretId = secretId,
        ),
    )
}

private const val REQUEST_DELAY = 5_000L // 5 seconds
