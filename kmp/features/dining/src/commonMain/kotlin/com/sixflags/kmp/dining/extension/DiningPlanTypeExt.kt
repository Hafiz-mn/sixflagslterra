package com.sixflags.kmp.dining.extension

import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_DININGPLAN_MEAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_DININGPLAN_SNACK
import com.sixflags.kmp.core.utils.StringResolver

internal fun DiningPlanType.labelText(stringResolver: StringResolver): String? {
    return when (this) {
        NONE -> null
        MEAL -> stringResolver.resolve(RESTAURANTMENU_DININGPLAN_MEAL)
        SNACK -> stringResolver.resolve(RESTAURANTMENU_DININGPLAN_SNACK)
    }
}
