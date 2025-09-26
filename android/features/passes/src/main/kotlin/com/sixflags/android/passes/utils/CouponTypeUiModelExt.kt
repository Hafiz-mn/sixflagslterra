package com.sixflags.android.passes.utils

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.theme.PastelBlue
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.PastelNavy
import com.sixflags.android.core.ui.theme.PastelOrange
import com.sixflags.android.core.ui.theme.PastelPurple
import com.sixflags.android.core.ui.theme.TextColorCouponAdmissions
import com.sixflags.android.core.ui.theme.TextColorCouponAttractions
import com.sixflags.android.core.ui.theme.TextColorCouponDining
import com.sixflags.android.core.ui.theme.TextColorCouponGames
import com.sixflags.android.core.ui.theme.TextColorCouponRetail
import com.sixflags.android.passes.R
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ADMISSIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ATTRACTIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.DINING
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.GAMES
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.OTHER
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.RETAIL

@DrawableRes
fun CouponTypeUiModel.toDrawableRes(): Int {
    return when (this) {
        ADMISSIONS -> R.drawable.ic_coupon_admissions
        ATTRACTIONS -> R.drawable.ic_coupon_attractions
        DINING -> R.drawable.ic_coupon_dining
        GAMES -> R.drawable.ic_coupon_games
        RETAIL -> R.drawable.ic_coupon_retail
        OTHER -> R.drawable.ic_coupon_other
    }
}

fun CouponTypeUiModel?.asColor(): Color {
    return when (this) {
        ADMISSIONS -> PastelNavy
        ATTRACTIONS -> PastelPurple
        DINING -> PastelGreen
        GAMES -> PastelOrange
        RETAIL -> PastelBlue
        else -> PastelNavy
    }
}

fun CouponTypeUiModel?.asTextColor(): Color {
    return when (this) {
        ADMISSIONS -> TextColorCouponAdmissions
        ATTRACTIONS -> TextColorCouponAttractions
        DINING -> TextColorCouponDining
        GAMES -> TextColorCouponGames
        RETAIL -> TextColorCouponRetail
        else -> TextColorCouponAdmissions
    }
}
