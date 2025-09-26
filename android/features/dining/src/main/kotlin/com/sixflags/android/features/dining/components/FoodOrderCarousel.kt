package com.sixflags.android.features.dining.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.SixFlagsHorizontalPagerIndicator
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_40
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.IconSmall
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.SecondaryGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.dining.R
import com.sixflags.kmp.dining.presentation.restaurants.model.PendingFoodOrderUiModel
import com.sixflags.kmp.utils.UiTags.Orders.ORDER_STATUS_TOAST

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FoodOrderCarousel(
    modifier: Modifier = Modifier,
    orders: ImmutableList<PendingFoodOrderUiModel>,
    onOrderClick: (orderId: String) -> Unit,
) {
    val pagerState = rememberPagerState { orders.count() }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = RadiusLarge, topEnd = RadiusLarge))
            .background(White),
    ) {
        orders.count()
        HorizontalPager(
            modifier = modifier,
            state = pagerState,
        ) { index ->
            val order = orders[index]
            PendingFoodOrderBox(
                order = order,
                onClick = { onOrderClick(order.orderId) },
            )
        }
        VerticalSpacer(size = SpacingXXXSmall)
        if (orders.count() > 1) {
            SixFlagsHorizontalPagerIndicator(
                modifier = Modifier.align(CenterHorizontally),
                indicatorCount = orders.count(),
                pagerState = pagerState,
                activeColor = TertiaryDarkGreen,
                inactiveColor = TertiaryDarkGreen.copy(alpha = ALPHA_40),
            )
            VerticalSpacer(size = SpacingXXSmall)
        }
    }
}

@Composable
private fun PendingFoodOrderBox(
    order: PendingFoodOrderUiModel,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusLarge))
            .background(PastelGreen)
            .clickable(onClick = onClick)
            .padding(SpacingXXLarge)
            .tag(ORDER_STATUS_TOAST),
    ) {
        Row(Modifier.fillMaxWidth()) {
            ProgressIcon(inProgress = order.inProgress)
            HorizontalSpacer(size = SpacingLarge)
            Column(modifier = Modifier.weight(ONE)) {
                SixflagsText.Button(
                    text = order.titleText,
                    textColor = TertiaryDarkGreen,
                )
                SixflagsText.Button(
                    text = order.captionText,
                    textColor = TertiaryDarkGreen,
                    textSize = TextSizeSmall,
                )
            }
        }
    }
}

@Composable
private fun ProgressIcon(inProgress: Boolean) {
    Box(contentAlignment = Center) {
        val iconRes = if (inProgress) R.drawable.ic_pending_order else R.drawable.ic_check
        Icon(
            modifier = Modifier.size(IconSmall),
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = TertiaryDarkGreen,
        )
        if (inProgress) {
            CircularProgressIndicator(
                modifier = Modifier.size(IconLarge),
                backgroundColor = Transparent,
                color = SecondaryGreen,
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(IconLarge),
                backgroundColor = Transparent,
                color = SecondaryGreen,
                progress = ONE,
            )
        }
    }
}

@Preview
@Composable
private fun FoodOrderCarousel_Preview() {
    val items = listOf(
        PendingFoodOrderUiModel(
            orderId = "123",
            titleText = "Your order is being prepared",
            captionText = "Casa De Churros  •  CAS092HG",
            inProgress = true,
        ),
        PendingFoodOrderUiModel(
            orderId = "123",
            titleText = "Your order is being prepared",
            captionText = "Casa De Churros  •  CAS092HG",
            inProgress = false,
        ),
    )
    FoodOrderCarousel(orders = items.toImmutableList(), onOrderClick = {})
}
