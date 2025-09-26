package com.sixflags.android.core.ui.theme

import androidx.compose.material.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.font.FontWeight.Companion.Medium
import androidx.compose.ui.text.font.FontWeight.Companion.Normal
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.text.style.LineHeightStyle
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXXLarge

private val defaultFontFamily = FontFamily(
    Font(R.font.outfit_regular, Normal), // 400
    Font(R.font.outfit_medium, Medium), // 500
    Font(R.font.outfit_semibold, SemiBold), // 600
    Font(R.font.outfit_bold, Bold), // 700
)

val SixFlagsTypography = Typography(
    defaultFontFamily = defaultFontFamily,
    body1 = TextStyle(
        fontWeight = SemiBold,
        fontSize = TextSizeDefault,
        color = ColorText,
    ).trimPadding(),
    h1 = TextStyle(
        fontWeight = Bold,
        fontSize = TextSizeXXLarge,
        color = ColorText,
    ).trimPadding(),
    h2 = TextStyle(
        fontWeight = Bold,
        fontSize = TextSizeXLarge,
        color = ColorText,
    ).trimPadding(),
    h3 = TextStyle(
        fontWeight = Bold,
        fontSize = TextSizeMedium,
        color = ColorText,
    ).trimPadding(),
    button = TextStyle(
        fontWeight = SemiBold,
        fontSize = TextSizeMedium,
        color = Color.White,
    ).trimPadding(),
    caption = TextStyle(
        fontWeight = SemiBold,
        fontSize = TextSizeXSmall,
        color = ColorTextCaption,
    ).trimPadding(),
)

@Suppress("DEPRECATION")
fun TextStyle.trimPadding(): TextStyle {
    return this.copy(
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both,
        ),
        platformStyle = PlatformTextStyle(
            includeFontPadding = false,
        ),
    )
}
