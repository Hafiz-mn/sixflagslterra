package com.sixflags.android.features.dining.utils

import androidx.annotation.DrawableRes
import com.sixflags.android.dining.R
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.DINING_PASS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.MOBILE_FOOD_ORDERING

@DrawableRes
fun RestaurantOptionFilter.asDrawableRes(): Int = when (this) {
    DINING_PASS -> R.drawable.ic_dining_pass
    MOBILE_FOOD_ORDERING -> R.drawable.ic_mobile
}
