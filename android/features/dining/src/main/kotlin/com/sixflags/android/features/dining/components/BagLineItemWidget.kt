package com.sixflags.android.features.dining.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign.Companion.End
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.kmp.dining.presentation.bag.model.BagItemUiModel
import com.sixflags.kmp.utils.UiTags.Checkout.CART_ITEM
import com.sixflags.kmp.utils.UiTags.Checkout.ITEM_ADD_ONS
import com.sixflags.kmp.utils.UiTags.Checkout.ITEM_DISCOUNTS
import com.sixflags.kmp.utils.UiTags.Checkout.ITEM_SUBTOTAL

@Composable
fun BagLineItemWidget(
    item: BagItemUiModel,
    onTitleClick: (() -> Unit)? = null,
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    Column(modifier = Modifier.tag(CART_ITEM)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            SixflagsText.Button(
                modifier = Modifier
                    .clickable(onClick = onTitleClick)
                    .weight(ONE),
                text = item.title,
                textColor = if (onTitleClick != null) ColorSecondary else ColorText,
            )
            SixflagsText.Button(
                modifier = Modifier.tag(ITEM_SUBTOTAL),
                text = item.price,
                textAlign = End,
            )
        }
        VerticalSpacer(SpacingXXXSmall)
        item.captions.forEach { caption ->
            SixflagsText.S4(
                modifier = Modifier.tag(ITEM_ADD_ONS),
                text = caption,
                textSize = TextSizeSmall,
            )
        }
        item.diningPlanText?.let {
            RestaurantExtras(
                modifier = Modifier.tag(ITEM_DISCOUNTS),
                showDiningPass = true,
                showFoodOrdering = false,
                diningPassLabel = it,
            )
        }
        VerticalSpacer(SpacingLarge)
        footerContent()
        ColumnDivider()
        VerticalSpacer(SpacingXXLarge)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun BagLineItemWidget_Preview() {
    val model = BagItemUiModel(
        itemId = "123",
        lineId = "123",
        title = "Double Cheeseburger with Choice of Sides With a really long name to check text wrapping",
        price = "$167.79",
        captions = listOf(
            "Seasoned Fries",
            "Add a Cookie",
            "Add a Regular Fountain Beverage",
        ),
        diningPlanText = "Dining Pass: Meal",
        quantity = 7,
    )
    BagLineItemWidget(item = model, onTitleClick = null, footerContent = {})
}
