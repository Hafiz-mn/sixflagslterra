package com.sixflags.kmp.core.ui.analytics.events

interface AnalyticsEvent {
    val key: String
    val params: Map<String, String>
}

object AnalyticsKeys {
    const val ID = "id"
    const val PAGE_TITLE = "page_title"

    const val PROP_PARK = "Park"

    const val ORIGIN = "origin"

    const val ORIGIN_HOME = "home"
    const val ORIGIN_BURGER = "burger"

    const val VALUE_TRUE = "true"
    const val VALUE_FALSE = "false"

    const val FILTER = "filter"
    const val FILTERS = "filters"

    // Dining
    const val RESTAURANT_COUNT = "restaurant_count"
    const val RESTAURANT_ID = "restaurant_id"
    const val RESTAURANT_NAME = "restaurant_name"
    const val RESTAURANT_TYPE = "restaurant_type"
    const val HAS_DINING_PASS = "dining_pass"
    const val HAS_MFO = "mobile_food_ordering"
    const val SPONSOR = "restaurant_sponsor"
    const val SEARCH_QUERY = "search_query"
    const val FOOD_ID = "food_id"
    const val FOOD_NAME = "food_name"
    const val FOOD_PRICE = "food_price"
    const val DINING_PASS = "dining_pass_type"
    const val QUANTITY = "quantity"
    const val FOOD_COUNT = "food_count"
    const val TOTAL_PRICE = "total_price"
    const val MEAL_CREDIT_USED = "meal_credit_used_count"
    const val SNACK_CREDIT_USED = "snack_credit_used_count"
    const val PAYMENT_METHOD = "payment_method"
    const val ORDER_ID = "order_id"
    const val ORDER_STATUS = "status"

    // Rides
    const val RIDE_COUNT = "ride_count"
}
