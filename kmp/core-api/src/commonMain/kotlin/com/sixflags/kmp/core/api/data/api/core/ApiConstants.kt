package com.sixflags.kmp.core.api.data.api.core

import com.sixflags.kmp.core.api.data.api.core.ApiPath.AUTHENTICATION
import com.sixflags.kmp.core.api.data.api.core.ApiPath.MOBILE_API

object Endpoints {

    private const val VERSION_3 = "v3"
    const val BASE_URL_GC_NEW_WALLET = "https://prod.cf-mobile.com"
    const val FOLIO_GC_NEW_WALLET = "legacy/folio"
    const val FOLIO_REDEEMABLES_GC_NEW_WALLET = "legacy/folio/redeemables"

    const val AUTH = "$AUTHENTICATION/identity/connect/token"
    const val PARKS = "$MOBILE_API/$VERSION_3/park"
    private const val RIDES = "$MOBILE_API/$VERSION_3/ride"
    private const val RESTAURANTS = "$MOBILE_API/$VERSION_3/restaurant"
    private const val SHOPS = "$MOBILE_API/$VERSION_3/shop"
    private const val EVENTS = "$MOBILE_API/$VERSION_3/event"
    private const val SHOWS = "$MOBILE_API/$VERSION_3/entertainment"
    const val FOLIO = "$MOBILE_API/$VERSION_3/folio"
    const val REDEEMABLE = "$MOBILE_API/$VERSION_3/redeemable"
    const val ORDERS = "$MOBILE_API/$VERSION_3/ecom/orderLookup"
    const val FOOD_ORDERING_LOCATION = "$MOBILE_API/$VERSION_3/FoodOrdering/location"
    const val FOOD_ORDERING_NOTIFICATION_TOKEN =
        "$MOBILE_API/$VERSION_3/FoodOrdering/notifications/token"
    const val FOOD_ORDERING_PAYMENT_TOKEN = "$MOBILE_API/$VERSION_3/FoodOrdering/token"
    const val FOOD_ORDERING_TOTAL = "$MOBILE_API/$VERSION_3/FoodOrdering/total"
    const val FOOD_ORDERING_COMPLETE = "$MOBILE_API/$VERSION_3/FoodOrdering/complete"
    const val FOOD_ORDERING_HERE = "$MOBILE_API/$VERSION_3/FoodOrdering/here"
    const val FOOD_ORDERING_HISTORY = "$MOBILE_API/$VERSION_3/FoodOrdering/history"
    const val FOOD_ORDERING_DINING_INFO = "$MOBILE_API/$VERSION_3/FoodOrdering/dininginfo"

    private const val GAMING = "$MOBILE_API/$VERSION_3/GamerHouse"
    const val GAMING_SIGNUP = "$GAMING/register"
    const val GAMING_RESERVATION = "$GAMING/reservation"
    const val GAMING_AVAILABLE_SCHEDULE = "$GAMING/scheduleBlocksAvailable"

    fun cancelGamingSlot(id: Long) = "$GAMING_RESERVATION/$id"

    val AFP_GUEST_SAFETY_URL = "https://www.sixflags.com/national/guest-safety".sanitiseUrl()

    fun appleWalletUrl(folioId: String, mediaNumber: String, parkId: Int, isDayPass: Boolean): String {
        return if (isDayPass) {
            "$MOBILE_API/$VERSION_3/appleWallet/getDailyPass/$folioId/$parkId"
        } else {
            "$MOBILE_API/$VERSION_3/appleWallet/getSeasonPass/$folioId/$mediaNumber"
        }
    }

    private fun parkById(parkId: Int) = "$PARKS/$parkId"

    fun eventById(eventId: Int) = "$EVENTS/$eventId"
    fun parkEvents(parkId: Int) = "${parkById(parkId)}/event"

    fun rideById(rideId: Int) = "$RIDES/$rideId"
    fun parkRides(parkId: Int) = "${parkById(parkId)}/ride"

    fun restaurantById(restaurantId: Int) = "$RESTAURANTS/$restaurantId"
    fun restaurantByIdTuna(restaurantId: Int) = "api/restaurant/$restaurantId/menus"
    fun parkRestaurants(parkId: Int) = "${parkById(parkId)}/restaurant"
    fun parkRestaurantsTuna(parkId: Int) = "api/park/$parkId/restaurant"
    fun foodOrderingLocations(parkId: Int) = "$MOBILE_API/$VERSION_3/FoodOrdering/$parkId/locations"

    fun folioRedeemables(folioId: String) = "$FOLIO/$folioId/redeemable"
    fun folioCoupons(folioId: String) = "$FOLIO/$folioId/coupon"
    fun couponDetail(couponCode: String) = "$MOBILE_API/$VERSION_3/Coupon/$couponCode"

    fun orderItems(orderNumber: String) = "$ORDERS/$orderNumber"
    fun passesForPark(parkId: Int) = "$MOBILE_API/$VERSION_3/ticket/ticketAndPassesProducts/$parkId"

    fun parkShops(parkId: Int) = "${parkById(parkId)}/shop"
    fun shopById(shopId: Int) = "$SHOPS/$shopId"

    fun showById(showId: Int) = "$SHOWS/$showId"
    fun parkShows(parkId: Int) = "${parkById(parkId)}/entertainment"

    fun reservationsByDeviceId(deviceId: String) = "$GAMING/myReservations/$deviceId"

    fun licensePlatesUpdate(redeemableId: String) = "$REDEEMABLE/$redeemableId/licensePlates"
    fun licensePlatesValidation(redeemableId: String) = "$REDEEMABLE/checkLicensePlateIsEditable/$redeemableId"

    // Concept 3D
    const val CATEGORIES = "categories"
    const val LOCATIONS = "locations"
    const val CONFIG = "config"
}

object ApiKeys {
    const val KEY_AUTHORIZATION = "Authorization"
    const val KEY_LANGUAGE = "Accept-Language"
    const val KEY_GRANT_TYPE = "grant_type"
    const val KEY_SCOPE = "scope"
}

object ApiPath {
    const val AUTHENTICATION = "authentication"
    const val MOBILE_API = "mobileapi"
    const val FOOD_ORDERING = "FoodOrdering"
}

object ApiConstants {
    const val SCOPE_MOBILE = "mobileApp"
    const val GRANT_CREDENTIALS = "client_credentials"

    const val GAMER_HOUSE_CATEGORY = "EventCategorySpecial"
}

object ApiQueryParams {
    const val PARAM_API_KEY = "key"
    const val PARAM_MAP_ID = "map"
    const val PARAM_DEFAULTS = "defaults"
    const val PARAM_CHILD_IDS = "childIds"
    const val PARAM_PARK_ID = "parkId"
    const val PARAM_STATION_TYPE = "stationType"
    const val STORE_CODE = "storeCode"
    const val BARCODE = "barcode"
}
