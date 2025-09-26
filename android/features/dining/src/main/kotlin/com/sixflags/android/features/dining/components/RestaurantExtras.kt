package com.sixflags.android.features.dining.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.IconSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.dining.R.drawable
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_DINING_PASS
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_MOBILE_ORDERING

@Composable
fun RestaurantExtras(
    modifier: Modifier = Modifier,
    showDiningPass: Boolean,
    showFoodOrdering: Boolean,
    diningPassLabel: String = stringResource(id = R.string.AddOn_DiningPass_Title),
    mobileOrderingLabel: String = stringResource(id = R.string.Restaurants_MobileOrdering_Label),
) {
    Row(modifier = modifier.padding(top = SpacingXXXSmall)) {
        if (showFoodOrdering) {
            RestaurantFeatureText(
                label = mobileOrderingLabel,
                iconRes = drawable.ic_mobile_ordering,
                tag = RESTAURANT_MOBILE_ORDERING,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
        }
        if (showDiningPass) {
            RestaurantFeatureText(
                color = PastelGreen,
                shape = RoundedCornerShape(PERCENT_HALF),
                label = diningPassLabel,
                iconRes = drawable.ic_dining_pass,
                tag = RESTAURANT_DINING_PASS,
            )
        }
    }
}

@Composable
private fun RestaurantFeatureText(
    color: Color = Transparent,
    shape: Shape = RectangleShape,
    label: String,
    @DrawableRes iconRes: Int,
    tag: String,
) {
    Row(
        verticalAlignment = CenterVertically,
        modifier = Modifier
            .background(
                color = color,
                shape = shape,
            )
            .padding(
                start = if (tag == RESTAURANT_MOBILE_ORDERING) Zero else SpacingXXSmall,
                end = SpacingXXSmall,
                top = SpacingXXXXXSmall,
                bottom = SpacingXXXXXSmall,
            ),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(IconSmall),
        )
        HorizontalSpacer(SpacingXXXXXSmall)
        SixflagsText.BodySemiBold(
            modifier = Modifier.tag(tag),
            text = label,
            textColor = TertiaryDarkGreen,
            textSize = TextSizeSmall,
        )
    }
}
