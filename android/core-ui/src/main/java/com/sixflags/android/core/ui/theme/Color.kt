@file:Suppress("MagicNumber")

package com.sixflags.android.core.ui.theme

import androidx.compose.material.lightColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_80
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_90

@Suppress("MagicNumber")
val ColorPrimary = Color(color = 0xFF122E44)
val ColorSecondary = Color(color = 0xFF005AA1)
val ColorBackground = Color(0xFFFFFFFF)
val ColorText = Color(color = 0xFF010101)
val ColorTextCaption = ColorText.copy(alpha = 0.5F)
val ColorButtonSecondary = Color(0xFFE6EFF6)
val Tertiary = Color(0xFF676767)
val TertiaryLight = Color(0xFFE6EFF6)
val TertiaryDarkest = Color(0xFFB9141A)
val ErrorBackground = Color(0xFFF8E7E8)

val ColorTextBlueMagenta = Color(color = 0xFF252364)

internal val SixFlagsLightPalette =
    lightColors(
        primary = ColorPrimary,
        onPrimary = White,
        primaryVariant = ColorPrimary,
        secondary = ColorSecondary,
        secondaryVariant = ColorSecondary,
        onSecondary = White,
        background = White,
        onBackground = ColorText,
        surface = ColorBackground,
        onSurface = ColorText,
    )

internal val SixFlagsDarkPalette = SixFlagsLightPalette

val PrimaryNavyBlue = Color(color = 0xFF122E44)
val SecondaryNavyBlue = Color(color = 0xFF003F71)
val SecondaryDarkBlue = Color(0xFF005AA1)
val BlackBackground = Color(color = 0xFF000000)
val SecondaryYellow = Color(0xFFFFD100)
val DarkYellow = Color(0xFFFFB02C)
val SpeedyYellow = Color(0xFFFCE45D)
val LightGray = Color(color = 0xFF535353)
val TertiaryDarkGreen = Color(color = 0xFF3A814C)
val SecondaryGreen = Color(color = 0xFF6ABD46)
val ColorBorder = Color(color = 0x20000000)
val PaleGray = Color(color = 0xFFF4F4F4)
val TextInputBorder = Color(color = 0xFF676767).copy(alpha = 0.4F)
val SecondaryPurple = Color(color = 0xFF9561A7)
val PrimaryRed = Color(color = 0xFFB9141A)
val TertiaryRed = Color(color = 0x1AC62A1D)
val SecondaryBlue = Color(0xFF1D99D6)
val TertiaryLightBlue = Color(0xFFE6EFF6)

// Pastels
val PastelOrange = Color(0xFFFCE5D3)
val PastelPurple = Color(0xFFEADFED)
val PastelGreen = Color(0xFFE1F2DA)
val PastelBlue = Color(0xFFD2EBF7)
val PastelNavy = Color(0xFFDBE0E3)

val ShimmerColorLight = Color(color = 0xFFF0F2F5)
val ShimmerColorMedium = Color(color = 0xFFDEE2E9)

val SecondaryOrange = Color(color = 0xFFFCE5D3)
val PrimaryBrown = Color(color = 0xFF914A14)

val WhiteFadeOutGradientColors =
    listOf(
        Transparent,
        White.copy(ALPHA_80),
        White,
        White,
    )

val FadeInListGradientColors =
    listOf(
        Transparent,
        Black,
        Black,
        Black,
    )

val FadeOutListGradientColors =
    listOf(
        Black,
        Black,
        Black,
        Transparent,
    )

val FadeInFadeOutListGradientColors =
    listOf(
        Transparent,
        Black,
        Black,
        Black,
        Transparent,
    )

val ContentScrimGradientColors =
    listOf(
        Transparent,
        Black.copy(alpha = ALPHA_90),
    )

// Passes
val GoldPassColor = Color(0xFFA49169)
val OtherPassColor = Color(0xFF005AA1)
val PlatinumPassColor = Color(0xFF828182)
val DiamondPassColor = Color(0xFF000000)
val RedPassColor = Color(0xFFDC1B26)
val ParkingTextPassColor = Color(0xFF3697C8)
val SpeedyPassColor = Color(0xFFCD3400)
val DiningPassColor = Color(0xFF3A814C)
val ExpiredPillColor = Color(0xFF33B2AC)

val GoldPassRadiantColors =
    listOf(
        Color(0xFFFFEBC5).copy(alpha = 0.8F),
        Color(0xFFFFEBC5).copy(alpha = 0F),
    )
val PlatinumPassRadiantColors =
    listOf(
        Color(0xFFD6D6D6).copy(alpha = 0.8F),
        Color(0xFFD6D6D6).copy(alpha = 0F),
    )
val DiamondPassRadiantColors =
    listOf(
        Color(0xFF656D72).copy(alpha = 0.8F),
        Color(0xFF656D72).copy(alpha = 0F),
    )
val RedPassRadiantColors =
    listOf(
        Color(0xFFDC1B26).copy(alpha = 0F),
        Color(0xFF930009).copy(alpha = 0.8F),
    )
val OtherPassRadiantColors =
    listOf(
        Color(0xFF9561A7).copy(alpha = 0.8F),
        Color(0xFF9561A7).copy(alpha = 0F),
    )

val SpeedyPassRadiantColors =
    listOf(
        Color(0xFFF18F43).copy(alpha = 0.8F),
        Color(0xFFF18F43).copy(alpha = 0F),
    )

val DiningPassRadiantColors =
    listOf(
        Color(0xFF3A814C).copy(alpha = 0.8F),
        Color(0xFF3A814C).copy(alpha = 0F),
    )

val GroupPassRadiantColors =
    listOf(
        OtherPassColor,
        OtherPassColor,
    )

val FrightPassRadiantColors =
    listOf(
        Color(0xFF656D72).copy(alpha = 0.8F),
        Color(0xFF656D72).copy(alpha = 0F),
    )

// Coupons
val TextColorCouponAdmissions = ColorPrimary
val TextColorCouponAttractions = Color(0xFF5C3181)
val TextColorCouponDining = Color(0xFF077942)
val TextColorCouponGames = Color(0xFFA43D18)
val TextColorCouponRetail = ColorSecondary

// Dining
val MenuFilterBackground = Color(0xFFE7EAEC)
val MealCreditRedeemedCardBackground = Color(0xFFFCF8F8)

// Bottom Nav
val BottomNavInactiveIconGrey = Color(0xFFC3C7CD)
val BottomNavInactiveTextGrey = Color(0xFF697382)

val ColaRed = Color(0xFFE61D2A)
