package com.sixflags.android.features.dining.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXXXLarge
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.dining.R
import com.sixflags.kmp.utils.UiTags.Checkout.DECREASE_QUANTITY
import com.sixflags.kmp.utils.UiTags.Checkout.INCREASE_QUANTITY
import com.sixflags.kmp.utils.UiTags.Checkout.ITEM_QUANTITY

@Composable
fun MenuItemQuantityWidget(
    modifier: Modifier,
    quantity: Int,
    decreaseQuantity: () -> Unit,
    increaseQuantity: () -> Unit,
    isForCheckout: Boolean = false,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundedIconButton(
            modifier =
            Modifier
                .tag(DECREASE_QUANTITY)
                .size(if (isForCheckout) IconDefault else IconLarge),
            iconRes = R.drawable.ic_minus,
            backgroundColor =
            if (quantity > 1 || isForCheckout) {
                TertiaryLight
            } else {
                TertiaryLight.copy(alpha = UiConstants.ALPHA_50)
            },
            iconTint =
            if (quantity > 1 || isForCheckout) {
                ColorPrimary
            } else {
                ColorPrimary.copy(alpha = UiConstants.ALPHA_50)
            },
            onClick = decreaseQuantity,
        )
        SixflagsText.H5(
            modifier =
            Modifier
                .tag(ITEM_QUANTITY)
                .padding(horizontal = SpacingXXLarge),
            text = quantity.toString(),
            textSize = if (isForCheckout) TextSizeDefault else TextSizeXXXLarge,
        )
        RoundedIconButton(
            modifier =
            Modifier
                .tag(INCREASE_QUANTITY)
                .size(if (isForCheckout) IconDefault else IconLarge),
            iconRes = R.drawable.ic_add,
            backgroundColor = TertiaryLight,
            iconTint = ColorPrimary,
            onClick = increaseQuantity,
        )
    }
}

@Preview
@Composable
private fun QuantityWidget_Preview() {
    Column(Modifier.background(Color.White)) {
        MenuItemQuantityWidget(
            modifier = Modifier,
            quantity = 1,
            decreaseQuantity = {},
            increaseQuantity = {},
            isForCheckout = true,
        )
        MenuItemQuantityWidget(
            modifier = Modifier,
            quantity = 2,
            decreaseQuantity = {},
            increaseQuantity = {},
        )
    }
}
