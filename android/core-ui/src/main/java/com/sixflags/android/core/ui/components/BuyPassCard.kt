package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_10
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.core.UiConstants.BUY_PASS_CARD_RATIO
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.ColorTextBlueMagenta
import com.sixflags.android.core.ui.theme.DiamondPassColor
import com.sixflags.android.core.ui.theme.DiamondPassRadiantColors
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.DiningPassColor
import com.sixflags.android.core.ui.theme.DiningPassRadiantColors
import com.sixflags.android.core.ui.theme.GoldPassColor
import com.sixflags.android.core.ui.theme.GoldPassRadiantColors
import com.sixflags.android.core.ui.theme.GroupPassRadiantColors
import com.sixflags.android.core.ui.theme.OtherPassColor
import com.sixflags.android.core.ui.theme.OtherPassRadiantColors
import com.sixflags.android.core.ui.theme.PlatinumPassColor
import com.sixflags.android.core.ui.theme.PlatinumPassRadiantColors
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.RedPassColor
import com.sixflags.android.core.ui.theme.RedPassRadiantColors
import com.sixflags.android.core.ui.theme.SpeedyPassColor
import com.sixflags.android.core.ui.theme.SpeedyPassRadiantColors
import com.sixflags.android.core.ui.theme.TertiaryLightBlue
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.core.ui.model.PassColorUiModel.DIAMOND
import com.sixflags.kmp.core.ui.model.PassColorUiModel.DINING
import com.sixflags.kmp.core.ui.model.PassColorUiModel.FRIGHT_FEST
import com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD
import com.sixflags.kmp.core.ui.model.PassColorUiModel.GROUP
import com.sixflags.kmp.core.ui.model.PassColorUiModel.LEGACY
import com.sixflags.kmp.core.ui.model.PassColorUiModel.OTHER
import com.sixflags.kmp.core.ui.model.PassColorUiModel.PLATINUM
import com.sixflags.kmp.core.ui.model.PassColorUiModel.PRESTIGE
import com.sixflags.kmp.core.ui.model.PassColorUiModel.RED
import com.sixflags.kmp.core.ui.model.PassColorUiModel.SILVER
import com.sixflags.kmp.core.ui.model.PassColorUiModel.SPEEDY
import com.sixflags.kmp.core.ui.presentation.app.ParkUrlProvider.LARONDE_PARK_ID

@Composable
fun BuyPassCard(
    modifier: Modifier = Modifier,
    passColor: PassColorUiModel,
    parkId: Int,
    cornerRadius: Dp = RadiusLarge,
    contentPadding: PaddingValues = PaddingValues(SpacingLarge),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
    footerContent: @Composable BoxScope.() -> Unit,
) {
    var gradientOffset by remember { mutableStateOf(Offset(0F, 0F)) }
    val brush = Brush.radialGradient(
        colors = passColor.asGradiantColor(),
        center = gradientOffset,
        radius = GRADIENT_RADIUS,
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(size = RadiusLarge))
            .background(color = TertiaryLightBlue),
    ) {
        RoundedBox(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(BUY_PASS_CARD_RATIO),
            backgroundColor = passColor.asRadiantColors(),
            paddingValues = PaddingValues(),
            onClick = onClick,
            radius = cornerRadius,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (parkId == LARONDE_PARK_ID) {
                            Modifier.onGloballyPositioned {
                                gradientOffset = it.boundsInParent().topRight
                            }.fillMaxWidth().background(brush)
                        } else {
                            passColor.getBackgroundImage()?.let {
                                Modifier.paint(
                                    painterResource(id = it),
                                    contentScale = ContentScale.FillBounds,
                                )
                            } ?: Modifier
                        },
                    )
                    .padding(contentPadding),
                content = content,
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            content = footerContent,
        )
    }
}

private fun PassColorUiModel.asBackgroundColor(): Color {
    return when (this) {
        GOLD -> GoldPassColor
        PLATINUM, SILVER -> ColorText.copy(alpha = ALPHA_20).compositeOver(PlatinumPassColor)
        DIAMOND, PRESTIGE -> White.copy(alpha = ALPHA_10).compositeOver(DiamondPassColor)
        RED -> White.copy(alpha = ALPHA_10).compositeOver(RedPassColor)
        OTHER, GROUP, LEGACY -> White.copy(alpha = ALPHA_20).compositeOver(OtherPassColor)
        SPEEDY -> ColorText.copy(alpha = ALPHA_20).compositeOver(SpeedyPassColor)
        DINING -> ColorText.copy(alpha = ALPHA_20).compositeOver(DiningPassColor)
        FRIGHT_FEST -> White.copy(alpha = ALPHA_10).compositeOver(DiamondPassColor)
    }
}

private fun PassColorUiModel.asGradiantColor(): List<Color> {
    return when (this) {
        GOLD -> GoldPassRadiantColors
        PLATINUM, SILVER -> PlatinumPassRadiantColors
        DIAMOND, PRESTIGE -> DiamondPassRadiantColors
        FRIGHT_FEST -> DiamondPassRadiantColors
        RED -> RedPassRadiantColors
        GROUP -> GroupPassRadiantColors
        OTHER, LEGACY -> OtherPassRadiantColors
        SPEEDY -> SpeedyPassRadiantColors
        DINING -> DiningPassRadiantColors
    }
}

private const val GRADIENT_RADIUS = 800F

@DrawableRes
private fun PassColorUiModel.getBackgroundImage(): Int? {
    return when (this) {
        PLATINUM, DIAMOND, RED, SPEEDY, DINING, FRIGHT_FEST -> null
        SILVER -> R.drawable.ic_bg_silver_pass
        GOLD -> R.drawable.ic_bg_gold_pass
        PRESTIGE -> R.drawable.ic_bg_prestige_pass
        OTHER, GROUP, LEGACY -> R.drawable.ic_bg_legacy_pass
    }
}

@Preview
@Composable
private fun BuyPassCard_Preview() {
    Column {
        BuyPassCard(
            passColor = SILVER,
            parkId = 29,
            content = {
                ConstraintLayout(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val (stampImage, logo, passName) = createRefs()

                    Image(
                        painter = painterResource(id = R.drawable.ic_stamp_all_park_passport),
                        contentDescription = null,
                        modifier = Modifier
                            .size(IconXXXLarge)
                            .constrainAs(stampImage) {
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                            },
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_six_flags_shadow),
                        contentDescription = null,
                        modifier = Modifier
                            .size(IconXXXLarge)
                            .constrainAs(logo) {
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                                start.linkTo(parent.start)
                            },
                    )

                    SixflagsText.Body(
                        modifier = Modifier.constrainAs(passName) {
                            bottom.linkTo(parent.bottom, margin = SpacingLarge)
                            start.linkTo(parent.start)
                        },
                        text = "2025 Gold membership".uppercase(),
                        textColor = White,
                        textStyle = TextStyle(
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(2.0f, 3.0f),
                                blurRadius = 3f,
                            ),
                        ),
                    )
                }
            },
            footerContent = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXXXXXSmall),
                ) {
                    SixflagsText.Body(
                        text = "ALL PARK PASSPORT Eligible".uppercase(),
                        textColor = ColorTextBlueMagenta,
                    )

                    VerticalSpacer(size = SpacingXXSmall)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = CenterVertically,
                    ) {
                        SixflagsText.Button(
                            text = stringResource(
                                id = R.string.BuyPass_PassCard_ActionText,
                            ),
                            textColor = PrimaryNavyBlue,
                        )

                        SixflagsButton.Primary(
                            contentPadding = PaddingValues(horizontal = Dimens.SpacingXXXXLarge),
                            text = "Buy Now",
                            onClick = {},
                        )
                    }
                }
            },
        )
    }
}
