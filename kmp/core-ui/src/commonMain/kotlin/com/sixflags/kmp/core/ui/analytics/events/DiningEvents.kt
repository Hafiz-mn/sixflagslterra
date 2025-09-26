package com.sixflags.kmp.core.ui.analytics.events

import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.analytics.AnalyticsProvider
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.DINING_PASS
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FILTER
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FILTERS
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FOOD_COUNT
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FOOD_ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FOOD_NAME
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.FOOD_PRICE
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.HAS_DINING_PASS
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.HAS_MFO
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.MEAL_CREDIT_USED
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORDER_ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORDER_STATUS
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.PAYMENT_METHOD
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.QUANTITY
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.RESTAURANT_COUNT
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.RESTAURANT_ID
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.RESTAURANT_NAME
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.RESTAURANT_TYPE
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.SEARCH_QUERY
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.SNACK_CREDIT_USED
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.TOTAL_PRICE
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.CHECKOUT_STARTED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.CUSTOMISE_MEAL_CLICKED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.CUSTOMISE_MEAL_COMPLETED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.DINING_PASS_APPLIED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.DINING_TAB_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FILTERS_APPLIED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FOOD_ADDED_TO_BAG
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FOOD_BAG_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FOOD_ORDER_NOTIFICATION_RECEIVED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FOOD_REMOVED_FROM_BAG
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.FOOD_SELECTED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.ORDER_CONFIRMATION_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.ORDER_REVIEW_VIEWED
import com.sixflags.kmp.core.ui.analytics.events.DiningKeys.RESTAURANT_SELECTED

sealed class DiningEvents {

    object DiningViewed : AnalyticsEvent {
        override val key = DINING_TAB_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
        )
    }

    class DiningFiltersApplied(
        filters: String,
        restaurantCount: String,
    ) : AnalyticsEvent {
        override val key: String = FILTERS_APPLIED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FILTER to filters,
            RESTAURANT_COUNT to restaurantCount,
        )
    }

    class RestaurantSelected(
        restaurant: Restaurant,
        filters: String,
        searchQuery: String,
    ) : AnalyticsEvent {
        override val key: String = RESTAURANT_SELECTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            HAS_MFO to restaurant.hasMobileFoodOrdering.toString(),
            FILTERS to filters,
            SEARCH_QUERY to searchQuery,
        )
    }

    class FoodSelected(
        menuItem: RichMenuItem,
        restaurant: Restaurant,
        searchQuery: String,
    ) : AnalyticsEvent {
        override val key: String = FOOD_SELECTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_ID to menuItem.id,
            FOOD_NAME to menuItem.name,
            FOOD_PRICE to menuItem.baseCost.toString(),
            DINING_PASS to menuItem.diningPlanType.toString(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            SEARCH_QUERY to searchQuery,
        )
    }

    class FoodCustomizeIntent(
        menuItem: RichMenuItem,
        restaurant: Restaurant,
    ) : AnalyticsEvent {
        override val key: String = CUSTOMISE_MEAL_CLICKED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_ID to menuItem.id,
            FOOD_NAME to menuItem.name,
            FOOD_PRICE to menuItem.baseCost.toString(),
            DINING_PASS to menuItem.diningPlanType.toString(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
        )
    }

    class CustomiseFoodCompleted(
        menuItem: RichMenuItem,
        restaurant: Restaurant,
    ) : AnalyticsEvent {
        override val key: String = CUSTOMISE_MEAL_COMPLETED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_ID to menuItem.id,
            FOOD_NAME to menuItem.name,
            FOOD_PRICE to menuItem.baseCost.toString(),
            DINING_PASS to menuItem.diningPlanType.toString(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
        )
    }

    class AddItemToBag(
        menuItem: RichMenuItem,
        restaurant: Restaurant,
        quantity: Int,
    ) : AnalyticsEvent {
        override val key: String = FOOD_ADDED_TO_BAG
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_ID to menuItem.id,
            FOOD_NAME to menuItem.name,
            FOOD_PRICE to menuItem.baseCost.toString(),
            DINING_PASS to menuItem.diningPlanType.toString(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            QUANTITY to quantity.toString(),
        )
    }

    class RemoveItemFromBag(
        menuItem: RichMenuItem,
        restaurant: Restaurant,
        quantity: Int,
    ) : AnalyticsEvent {
        override val key: String = FOOD_REMOVED_FROM_BAG
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_ID to menuItem.id,
            FOOD_NAME to menuItem.name,
            FOOD_PRICE to menuItem.baseCost.toString(),
            DINING_PASS to menuItem.diningPlanType.toString(),
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            QUANTITY to quantity.toString(),
        )
    }

    class FoodBagViewed(
        foodCount: String,
        restaurant: Restaurant,
        price: String,
    ) : AnalyticsEvent {
        override val key: String = FOOD_BAG_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            TOTAL_PRICE to price,
        )
    }

    class DiningPassApplied(
        foodCount: String,
        restaurant: Restaurant,
        mealCredit: String,
        snackCredit: String,
    ) : AnalyticsEvent {
        override val key: String = DINING_PASS_APPLIED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            MEAL_CREDIT_USED to mealCredit,
            SNACK_CREDIT_USED to snackCredit,
        )
    }

    class CheckoutStarted(
        foodCount: String,
        restaurant: Restaurant,
        totalPrice: String,
    ) : AnalyticsEvent {
        override val key: String = CHECKOUT_STARTED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            TOTAL_PRICE to totalPrice,
        )
    }

    class OrderReviewViewed(
        foodCount: String,
        restaurant: Restaurant,
        totalPrice: String,
    ) : AnalyticsEvent {
        override val key: String = ORDER_REVIEW_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            TOTAL_PRICE to totalPrice,
        )
    }

    class OrderConfirmationViewed(
        foodCount: String,
        restaurant: Restaurant,
        totalPrice: String,
        paymentMethod: String,
        orderId: String,
    ) : AnalyticsEvent {
        override val key: String = ORDER_CONFIRMATION_VIEWED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurant.id.toString(),
            RESTAURANT_NAME to restaurant.name,
            RESTAURANT_TYPE to restaurant.cuisines.joinToString(","),
            HAS_DINING_PASS to restaurant.acceptsDiningPass.toString(),
            TOTAL_PRICE to totalPrice,
            PAYMENT_METHOD to paymentMethod,
            ORDER_ID to orderId,
        )
    }

    class FoodOrderNotificationReceived(
        foodCount: String,
        restaurantId: Int,
        restaurantName: String?,
        restaurantCuisines: List<String>?,
        hasDiningPass: Boolean?,
        totalPrice: String,
        orderId: String,
        status: String,
    ) : AnalyticsEvent {
        override val key: String = FOOD_ORDER_NOTIFICATION_RECEIVED
        override val params: Map<String, String> = mapOf(
            ID to AnalyticsProvider.getDeviceId(),
            FOOD_COUNT to foodCount,
            RESTAURANT_ID to restaurantId.toString(),
            RESTAURANT_NAME to restaurantName.orEmpty(),
            RESTAURANT_TYPE to restaurantCuisines?.joinToString(",").orEmpty(),
            HAS_DINING_PASS to hasDiningPass.toString(),
            TOTAL_PRICE to totalPrice,
            ORDER_ID to orderId,
            ORDER_STATUS to status,
        )
    }
}

private object DiningKeys {
    const val DINING_TAB_VIEWED = "dining_tab_viewed"
    const val FILTERS_APPLIED = "dining_filters_applied"
    const val RESTAURANT_SELECTED = "restaurant_selected"
    const val FOOD_SELECTED = "food_selected"
    const val CUSTOMISE_MEAL_CLICKED = "food_customise_intent"
    const val CUSTOMISE_MEAL_COMPLETED = "food_customise_completed"
    const val FOOD_ADDED_TO_BAG = "food_added_to_bag"
    const val FOOD_REMOVED_FROM_BAG = "food_removed_from_bag"
    const val FOOD_BAG_VIEWED = "food_bag_viewed"
    const val DINING_PASS_APPLIED = "dining_pass_applied"
    const val CHECKOUT_STARTED = "checkout_started"
    const val ORDER_REVIEW_VIEWED = "order_review_viewed"
    const val ORDER_CONFIRMATION_VIEWED = "order_confirmation_viewed"
    const val FOOD_ORDER_NOTIFICATION_RECEIVED = "food_order_notification"
}
