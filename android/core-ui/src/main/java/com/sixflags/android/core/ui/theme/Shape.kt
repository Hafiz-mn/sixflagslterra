package com.sixflags.android.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Shapes
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.RadiusSmall

val SixFlagsShapes = Shapes(
    small = RoundedCornerShape(RadiusSmall), // Button & Snackbars
    medium = RoundedCornerShape(RadiusLarge), // Card components
    large = RoundedCornerShape(RadiusSmall), // Bottom Sheets
)
