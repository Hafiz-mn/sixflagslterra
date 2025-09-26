package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.theme.DarkYellow
import com.sixflags.android.core.ui.theme.ParkingTextPassColor
import com.sixflags.android.core.ui.theme.SecondaryBlue
import com.sixflags.android.core.ui.theme.SecondaryYellow
import com.sixflags.android.core.ui.theme.SpeedyYellow

enum class PassesItemCard(
    @DrawableRes val backgroundId: Int,
    @StringRes val titleText: Int,
    val titleColorId: Color,
    @StringRes val subtitleText: Int,
    @StringRes val buttonText: Int,
) {
    FLASH_PASS(
        backgroundId = R.drawable.bg_flash_pass_f,
        titleText = R.string.AddOn_FlashPass_Header,
        titleColorId = SecondaryYellow,
        subtitleText = R.string.AddOn_FlashPass_Title,
        buttonText = R.string.AddOn_FlashPass_CTA,
    ),
    PARKING_PASS(
        backgroundId = R.drawable.bg_parking_pass_f,
        titleText = R.string.AddOn_ParkingPass_Header,
        titleColorId = ParkingTextPassColor,
        subtitleText = R.string.AddOn_ParkingPass_Title,
        buttonText = R.string.AddOn_ParkingPass_CTA,
    ),
    DINING_PASS(
        backgroundId = R.drawable.bg_dining_pass_f,
        titleText = R.string.AddOn_DiningPass_Header,
        titleColorId = DarkYellow,
        subtitleText = R.string.AddOn_DiningPass_Title,
        buttonText = R.string.AddOn_DiningPass_CTA,
    ),
    DINING_PASS_FRENCH_IMAGE(
        backgroundId = R.drawable.bg_dining_pass_french,
        titleText = R.string.AddOn_DiningPass_Header,
        titleColorId = DarkYellow,
        subtitleText = R.string.AddOn_DiningPass_Title,
        buttonText = R.string.AddOn_DiningPass_CTA,
    ),
    SPEEDY_PASS(
        backgroundId = R.drawable.bg_speedy,
        titleText = R.string.AddOn_SpeedyPass_Content,
        titleColorId = SpeedyYellow,
        subtitleText = R.string.AddOn_SpeedyPass_Title,
        buttonText = R.string.AddOn_SpeedyPass_CTA,
    ),
    SPEEDY_PASS_NO_MOUSE(
        backgroundId = R.drawable.bg_speedy_no_mouse,
        titleText = R.string.AddOn_SpeedyPass_Content,
        titleColorId = SpeedyYellow,
        subtitleText = R.string.AddOn_SpeedyPass_Title,
        buttonText = R.string.AddOn_SpeedyPass_CTA,
    ),
    POM_VOM_PASS(
        backgroundId = R.drawable.bg_pom_vom,
        titleText = R.string.MyPictures_AddOn_Title,
        titleColorId = Color.White,
        subtitleText = R.string.MyPictures_AddOn_Subtitle,
        buttonText = R.string.MyPictures_AddOn_CTA,
    ),
    ALL_PARKS_PASS(
        backgroundId = R.drawable.bg_all_parks_banner,
        titleText = R.string.AddOn_AllParks_Title,
        titleColorId = SecondaryBlue,
        subtitleText = R.string.AddOn_AllParks_Content,
        buttonText = R.string.AddOn_FlashPass_CTA,
    ),
}
