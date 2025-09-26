package com.sixflags.kmp.core.ui.deeplinks

import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator.Companion.SIX_FLAGS_HOME

class DeepLinkProvider {

    companion object {

        fun createDeepLinkToRide(parkId: Int, rideId: Int): String {
            return "$SIX_FLAGS_HOME/park/$parkId/ride/$rideId"
        }

        fun createDeepLinkToRestaurant(parkId: Int, restaurantId: Int): String {
            return "$SIX_FLAGS_HOME/park/$parkId/restaurant/$restaurantId"
        }

        fun createDeepLinkToShow(parkId: Int, showId: Int): String {
            return "$SIX_FLAGS_HOME/park/$parkId/show/$showId"
        }

        fun createDeepLinkToFoodOrder(parkId: Int, restaurantId: Int, orderId: String): String {
            return "$SIX_FLAGS_HOME/park/$parkId/restaurant/$restaurantId/order/$orderId"
        }
    }
}
