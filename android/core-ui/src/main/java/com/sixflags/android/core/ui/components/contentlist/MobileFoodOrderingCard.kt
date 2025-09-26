package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ContentScale.Companion.FillBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.SecondaryYellow

@Suppress("detekt:UnusedParameter")
@Composable
fun MobileFoodOrderingCard(
    modifier: Modifier = Modifier,
    titleText: String,
    captionText: String,
    discount: Int,
    discountType: String,
    discountPrefix: String,
    onClick: () -> Unit,
) {
    ContentWidget(
        titleText = titleText,
        captionText = captionText,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SpacingNormal, start = SpacingNormal, end = SpacingNormal)
                .aspectRatio(UiConstants.MOBILE_FOOD_ORDERING_CARD_RATIO)
                .clip(RoundedCornerShape(Dimens.RadiusLarge)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.mobile_food_ordering_bg),
                modifier = Modifier.fillMaxSize(),
                contentDescription = null,
                contentScale = FillBounds,
            )
            if (discount > 0) {
                OfferBadge(
                    discount = discount,
                    discountPrefix = discountPrefix,
                    discountType = discountType,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(SpacingNormal),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    SixflagsText.BodySemiBold(
                        modifier = Modifier,
                        text = stringResource(id = R.string.Restaurants_MobileOrdering_Banner_Header),
                        textColor = SecondaryYellow,
                    )
                    VerticalSpacer(size = SpacingNormal)
                    SixflagsText.BodySemiBold(
                        modifier = Modifier,
                        text = stringResource(id = R.string.Restaurants_MobileOrdering_Banner_Content),
                        textColor = Color.White,
                    )
                }
                Column {
                    Row {
                        SixflagsText.BodySemiBold(
                            modifier = Modifier,
                            text = stringResource(id = R.string.Restaurants_MobileOrdering_Banner_CTA),
                            textColor = Color.White,
                        )
                        Icon(
                            modifier = Modifier.clickable(onClick = onClick),
                            painter = painterResource(id = R.drawable.ic_carret_right),
                            contentDescription = null,
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfferBadge(
    discount: Int,
    discountPrefix: String,
    discountType: String,
) {
    Box(
        modifier = Modifier
            .padding(SpacingXXXXSmall)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopEnd,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Image(
                painter = painterResource(id = R.drawable.sale_badge),
                contentDescription = null,
                contentScale = ContentScale.FillHeight,
                modifier = Modifier.height(106.dp),
            )
            val discountTypeStyle = SpanStyle(
                fontSize = Dimens.TextSizeSmall,
                fontWeight = FontWeight.Black,
            )
            val discountStyle = SpanStyle(
                fontSize = Dimens.TextSizeXXLarge,
                fontWeight = FontWeight.Black,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .rotate(degrees = 20f),
                verticalArrangement = Arrangement.spacedBy(space = (-8).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SixflagsText.Body(
                    modifier = Modifier.padding(horizontal = SpacingNormal),
                    annotatedText = buildAnnotatedString {
                        if (discount <= MobileFoodOrderingConstants.TEN_PERCENT) {
                            withStyle(discountTypeStyle) {
                                append(discountType)
                                appendLine()
                            }
                        }
                        withStyle(discountStyle) {
                            append("$discount%")
                            appendLine()
                            append(discountPrefix)
                        }
                    },
                    textColor = ColorPrimary,
                    text = "",
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                )
                if (discount > MobileFoodOrderingConstants.TEN_PERCENT) {
                    SixflagsText.Body(
                        modifier = Modifier.padding(horizontal = SpacingNormal),
                        annotatedText = buildAnnotatedString {
                            withStyle(discountTypeStyle) {
                                append(discountType)
                            }
                        },
                        textColor = ColorPrimary,
                        text = "",
                        lineHeight = 26.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

object MobileFoodOrderingConstants {
    const val DISCOUNT_TYPE = "BONUS"
    const val DISCOUNT_PREFIX = "OFF"
    const val DISCOUNT = 0
    const val TEN_PERCENT = 10
}

@Preview(device = Devices.PIXEL)
@Composable
private fun MobileFoodOrderingCard_Preview() {
    MobileFoodOrderingCard(
        titleText = "Mobile Food Ordering",
        captionText = "Skip the Line & Order Now",
        discount = 10,
        discountPrefix = "OFF",
        discountType = "BONUS",
    ) {}
}
