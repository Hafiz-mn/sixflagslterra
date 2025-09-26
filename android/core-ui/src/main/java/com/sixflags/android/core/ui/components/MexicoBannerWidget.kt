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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun MexicoBannerWidget(
    titleText: String?,
    captionText: String?,
    headerText: String,
    descriptionText: String,
    secondDescriptionText: String?,
    buttonText: String,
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
            SalesBadge(
                text = stringResource(id = R.string.Home_Sales_Banner_Badge_Text),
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
                        text = headerText,
                        textColor = Color.White,
                    )
                    SixflagsText.Body(
                        modifier = Modifier,
                        text = descriptionText,
                        textColor = Color.White,
                        textSize = TextSizeSmall,
                    )
                }
                Column {
                    secondDescriptionText?.let {
                        SixflagsText.Body(
                            modifier = Modifier,
                            text = secondDescriptionText,
                            textColor = Color.White,
                        )
                    }
                    VerticalSpacer(size = SpacingXXXXSmall)
                    Row {
                        SixflagsButton.Primary(
                            modifier = Modifier,
                            text = buttonText,
                            onClick = onClick,
                            followingIcon = R.drawable.ic_carret_right,
                        )
                    }
                }
            }
        }
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
fun SalesBadge(text: String) {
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
            modifier = Modifier
                .height(85.dp),
        )
        val subScript = SpanStyle(
            fontSize = 8.sp,
        )

        val mainStyle = SpanStyle(
            fontSize = TextSizeXXXSmall,
        )

        SixflagsText.Body(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(start = SpacingNormal, end = SpacingXXXXSmall)
                .rotate(degrees = 15f),
            text = buildAnnotatedString {
                withStyle(mainStyle) {
                    append(stringResource(id = R.string.Home_Sales_Banner_Badge_Text))
                }
                withStyle(subScript) {
                    append(" ")
                    append(stringResource(R.string.Home_Sales_Banner_Badge_Subtext))
                }
            }.toString(),
            textColor = Color.Black,
            textSize = TextSizeSmall,
        )
    }
}

@Preview
@Composable
private fun MexicoBannerWidget_Preview() {
    MexicoBannerWidget(
        titleText = "",
        captionText = "",
        headerText = "El mejor Regalo",
        descriptionText = "Del 15 al 31 de Diciembre de 2023",
        secondDescriptionText = "Ahorra $600.00 en Platinum Pass 2024!",
        background = R.drawable.bg_sales_banner,
        buttonText = "Comprar",
        onClick = {},
    )
}
