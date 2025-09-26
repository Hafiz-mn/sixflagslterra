package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkest
import com.sixflags.kmp.utils.UiTags.Common.LIST_ITEM_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.LIST_ITEM_TITLE

@Composable
fun SimpleRowItemCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorBackground,
    titleText: String,
    titleTextColor: Color = ColorText,
    descriptionText: String,
    descriptionTwoText: String,
    descriptionTextColor: Color = ColorText,
    expirationDayWarning: Boolean = false,
    isRedeemable: Boolean = false,
    redeemableText: String,
    onClick: (() -> Unit)? = null,
    startContent: @Composable RowScope.() -> Unit = {},
    endContent: @Composable RowScope.() -> Unit = {},
) {
    Card(
        elevation = ElevationDefault,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RadiusLarge),
        backgroundColor = backgroundColor,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(SpacingXXXSmall),
        ) {
            startContent()
            HorizontalSpacer(SpacingXXSmall)
            Column(
                modifier = Modifier.weight(UiConstants.ONE),
            ) {
                if (isRedeemable) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check),
                            contentDescription = null,
                            tint = ColorText,
                        )
                        HorizontalSpacer(SpacingXXXXXSmall)
                        SixflagsText.S4(
                            text = redeemableText,
                            textSize = TextSizeXSmall,
                            textColor = TertiaryDarkGreen,
                        )
                    }
                }
                SixflagsText.BodySemiBold(
                    modifier = Modifier.tag(LIST_ITEM_TITLE),
                    text = titleText,
                    textColor = titleTextColor,
                    maxLines = 2,
                )
                Row {
                    if (descriptionText.isNotEmpty()) {
                        VerticalSpacer(SpacingXXXXXSmall)
                        SixflagsText.S4(
                            modifier = Modifier.tag(LIST_ITEM_SUBTITLE),
                            text = descriptionText,
                            textSize = TextSizeXSmall,
                            textColor = if (expirationDayWarning) TertiaryDarkest else descriptionTextColor,
                        )
                    }

                    if (descriptionText.isNotEmpty() && descriptionTwoText.isNotEmpty()) {
                        VerticalSpacer(SpacingXXXXXSmall)
                        SixflagsText.S4(
                            text = "・",
                            textSize = TextSizeXSmall,
                            textColor = if (expirationDayWarning) TertiaryDarkest else descriptionTextColor,
                        )
                    }

                    if (descriptionTwoText.isNotEmpty()) {
                        VerticalSpacer(SpacingXXXXXSmall)
                        if (expirationDayWarning) {
                            WarningExpirationItem(descriptionTwoText, TertiaryDarkest)
                        } else {
                            SixflagsText.S4(
                                modifier = Modifier.tag(LIST_ITEM_SUBTITLE),
                                text = descriptionTwoText,
                                textSize = TextSizeXSmall,
                                textColor = if (expirationDayWarning) TertiaryDarkest else descriptionTextColor,
                            )
                        }
                    }
                }
            }
            endContent()
        }
    }
}

@Composable
private fun WarningExpirationItem(
    descriptionTwoText: String,
    descriptionTwoTextColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(id = R.drawable.ic_expired_alert),
            contentDescription = null,
            tint = ColorPrimary,
        )
        HorizontalSpacer(SpacingXXXXXSmall)
        SixflagsText.S4(
            text = descriptionTwoText,
            textSize = TextSizeXSmall,
            textColor = descriptionTwoTextColor,
        )
    }
}

@Preview
@Composable
private fun SimplerRowItemCard_Preview() {
    Column {
        SimpleRowItemCard(
            titleText = "January 27, 2021",
            descriptionText = "268277263628",
            descriptionTwoText = "Valid through 2023 season",
            onClick = {},
            startContent = {
                Image(
                    painter = painterResource(id = R.drawable.img_pass_success),
                    contentDescription = null,
                )
            },
            endContent = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_carret_right),
                    contentDescription = null,
                    tint = PrimaryNavyBlue,
                )
            },
            isRedeemable = true,
            redeemableText = "Redeemable",
        )

        VerticalSpacer(SpacingNormal)

        SimpleRowItemCard(
            titleText = "January 27, 2021",
            descriptionText = "268277263628",
            descriptionTwoText = "Valid through 2023 season",
            onClick = {},
            endContent = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_carret_right),
                    contentDescription = null,
                    tint = PrimaryNavyBlue,
                )
            },
            isRedeemable = true,
            redeemableText = "Redeemable",
        )

        VerticalSpacer(SpacingNormal)

        SimpleRowItemCard(
            titleText = "One day admission ticket for \$29.99",
            descriptionText = "Six flags Magic Mountain",
            descriptionTwoText = "Valid through 2023 season",
            onClick = {},
            endContent = {
                Box(
                    modifier = Modifier.padding(SpacingXXLarge),
                ) {
                    SixflagsButton.Primary(
                        text = "Add",
                        onClick = {},
                        modifier = Modifier.width(72.dp),
                    )
                }
            },
            isRedeemable = false,
            redeemableText = "Redeemable",
        )
    }
}
