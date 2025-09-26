package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.AMERICAN
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.ASIAN
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.BAR
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.CAFE
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.CLASSIC
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.HEALTHY
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.ITALIAN
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.MEXICAN
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.SEAFOOD
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.SNACKS
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.SWEETS
import com.sixflags.kmp.core.domain.restaurant.model.Cuisine.UNKNOWN
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_AMERICAN_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_ASIAN_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_BAR_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_CAFE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_CLASSIC_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_HEALTHY_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_ITALIAN_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_MEXICAN_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_SEAFOOD_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_SNACKS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_SWEETS_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.CUISINE_UNKNOWN_LABEL
import com.sixflags.kmp.core.utils.StringResolver

fun Cuisine.labelText(stringResolver: StringResolver): String {
    return when (this) {
        AMERICAN -> stringResolver.resolve(CUISINE_AMERICAN_LABEL)
        MEXICAN -> stringResolver.resolve(CUISINE_MEXICAN_LABEL)
        ITALIAN -> stringResolver.resolve(CUISINE_ITALIAN_LABEL)
        HEALTHY -> stringResolver.resolve(CUISINE_HEALTHY_LABEL)
        SWEETS -> stringResolver.resolve(CUISINE_SWEETS_LABEL)
        SNACKS -> stringResolver.resolve(CUISINE_SNACKS_LABEL)
        BAR -> stringResolver.resolve(CUISINE_BAR_LABEL)
        ASIAN -> stringResolver.resolve(CUISINE_ASIAN_LABEL)
        CLASSIC -> stringResolver.resolve(CUISINE_CLASSIC_LABEL)
        CAFE -> stringResolver.resolve(CUISINE_CAFE_LABEL)
        SEAFOOD -> stringResolver.resolve(CUISINE_SEAFOOD_LABEL)
        UNKNOWN -> stringResolver.resolve(CUISINE_UNKNOWN_LABEL)
    }
}
