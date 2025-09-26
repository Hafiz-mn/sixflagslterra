package com.sixflags.android.features.dining.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale.Companion.FillBounds
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.ListItemThumbSize
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.kmp.core.ui.analytics.model.FoodSchema
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.RichItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.SimpleItemUiModel
import com.sixflags.kmp.utils.UiTags.Dining.MENU_CALORIES
import com.sixflags.kmp.utils.UiTags.Dining.MENU_DINING_PASS
import com.sixflags.kmp.utils.UiTags.Dining.MENU_IMAGE
import com.sixflags.kmp.utils.UiTags.Dining.MENU_PRICE
import com.sixflags.kmp.utils.UiTags.Dining.MENU_TITLE
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_MENU_ITEM

@Composable
fun MenuItemWidget(
    modifier: Modifier = Modifier,
    menuItem: MenuItemUiModel,
    onClick: (String) -> Unit,
) {
    Column(
        modifier
            .tag(RESTAURANT_MENU_ITEM)
            .background(White),
    ) {
        when (menuItem) {
            is RichItemUiModel -> RichMenuItem(
                menuItem = menuItem,
                onClick = onClick,
            )
            is SimpleItemUiModel ->
                SixflagsText.Body(
                    modifier
                        .fillMaxWidth()
                        .background(White)
                        .padding(SpacingLarge),
                    text = menuItem.title,
                    textSize = TextSizeSmall,
                )
        }
        ColumnDivider(startIndent = SpacingLarge, endIndent = SpacingLarge)
    }
}

@Composable
private fun RichMenuItem(
    modifier: Modifier = Modifier,
    menuItem: RichItemUiModel,
    onClick: (String) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .clickable { onClick(menuItem.id) }
            .padding(SpacingLarge),
        verticalAlignment = Alignment.Top,
    ) {
        RemoteImage(
            modifier = Modifier
                .clip(RoundedCornerShape(RadiusLarge))
                .size(ListItemThumbSize)
                .tag(MENU_IMAGE),
            imageUrl = menuItem.thumbnailUrl,
            scale = FillBounds,
        )
        HorizontalSpacer(size = PaddingDefault)
        Column {
            SixflagsText.Body(
                modifier = Modifier.tag(MENU_TITLE),
                text = menuItem.title,
                textSize = TextSizeSmall,
            )
            VerticalSpacer(size = SpacingXXXXSmall)
            SixflagsText.S4(
                modifier = Modifier.tag(MENU_CALORIES),
                text = menuItem.calorieText,
                textSize = TextSizeSmall,
            )
            if (menuItem.diningPlanText == null) {
                VerticalSpacer(size = SpacingXXXLarge)
            } else {
                VerticalSpacer(size = SpacingXXXSmall)
                RestaurantExtras(
                    modifier.tag(MENU_DINING_PASS),
                    showDiningPass = true,
                    showFoodOrdering = false,
                    diningPassLabel = menuItem.diningPlanText.orEmpty(),
                )
                VerticalSpacer(size = SpacingXXXSmall)
            }
            SixflagsText.Body(
                modifier = Modifier.tag(MENU_PRICE),
                text = menuItem.priceText,
                textSize = TextSizeLarge,
            )
        }
    }
}

private fun RichItemUiModel.foodSchema(): FoodSchema {
    return FoodSchema(
        id = id,
        name = title,
        price = priceText,
        diningPassType = diningPlanText.toString(),
    )
}

@Preview
@Composable
fun RichMenuItem_Preview() {
    val items = listOf(
        RichItemUiModel(
            id = "123",
            title = "Bacon Cheeseburger with Fries",
            thumbnailUrl = "",
            calorieText = "1355 - 1615 kcal",
            priceText = "$13.64",
            diningPlanText = "Dining Pass: Meal",
        ),
        RichItemUiModel(
            id = "123",
            title = "Cheese Pizza Slice with Fries",
            thumbnailUrl = "",
            calorieText = "950 kcal",
            priceText = "$11.54",
            diningPlanText = null,
        ),
    )
    Column {
        items.forEach {
            RichMenuItem(menuItem = it, onClick = {})
        }
    }
}
