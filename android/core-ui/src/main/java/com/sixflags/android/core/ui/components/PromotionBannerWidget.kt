package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale.Companion.FillBounds
import androidx.compose.ui.layout.ContentScale.Companion.FillHeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXXXSmall

@Composable
fun PromotionBannerWidget(
    titleText: String?,
    captionText: String?,
    textHeading: String,
    textSubheading1: String,
    textSubheading2: String?,
    textButton: String,
    textRibbon: String,
    onClick: () -> Unit,
    @DrawableRes background: Int,
) {
    ContentWidget(
        titleText = titleText,
        captionText = captionText,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SpacingNormal, start = SpacingNormal, end = SpacingNormal)
                .aspectRatio(UiConstants.TICKET_BOX_RATIO_SALES)
                .clip(RoundedCornerShape(Dimens.RadiusLarge)),
        ) {
            Image(
                painter = painterResource(id = background),
                modifier = Modifier.fillMaxSize(),
                contentDescription = null,
                contentScale = FillBounds,
            )
            OfferBadge(
                text = textRibbon,
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(SpacingNormal),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    SixflagsText.H5(
                        modifier = Modifier,
                        text = textHeading,
                        textColor = Color.White,
                    )
                    SixflagsText.Body(
                        modifier = Modifier,
                        text = textSubheading1,
                        textColor = Color.White,
                        textSize = TextSizeSmall,
                    )
                }
                Column {
                    textSubheading2?.let { text ->
                        SixflagsText.Body(
                            modifier = Modifier,
                            text = text,
                            textColor = Color.White,
                        )
                    }
                    VerticalSpacer(size = SpacingXXXXSmall)
                    Row {
                        SixflagsButton.Primary(
                            modifier = Modifier,
                            text = textButton,
                            onClick = onClick,
                            followingIcon = R.drawable.ic_carret_right,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfferBadge(text: String) {
    Box(
        modifier = Modifier
            .padding(SpacingNormal)
            .fillMaxWidth(),
        contentAlignment = Alignment.TopEnd,
    ) {
        Image(
            painter = painterResource(id = R.drawable.sale_badge),
            contentDescription = null,
            contentScale = FillHeight,
            modifier = Modifier.height(85.dp),
        )

        val mainStyle = SpanStyle(
            fontSize = TextSizeXXXSmall,
        )

        SixflagsText.Body(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(start = SpacingNormal, end = SpacingNormal)
                .rotate(degrees = 15f),
            text = buildAnnotatedString {
                withStyle(mainStyle) {
                    append(text)
                }
            }.toString(),
            textColor = Color.Black,
            textSize = TextSizeSmall,
        )
    }
}

@Preview
@Composable
private fun PromotionBannerWidget_Preview() {
    PromotionBannerWidget(
        titleText = null,
        captionText = null,
        textHeading = "Black Friday Sales",
        textSubheading1 = "valid till 20th feb",
        textSubheading2 = "Do not miss this opportuniy",
        textButton = "Buy Now",
        textRibbon = "$999.00",
        background = R.drawable.bg_sales_banner,
        onClick = {},
    )
}
