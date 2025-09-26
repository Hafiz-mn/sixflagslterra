package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_10
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.DiamondPassColor
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.DiningPassColor
import com.sixflags.android.core.ui.theme.GoldPassColor
import com.sixflags.android.core.ui.theme.OtherPassColor
import com.sixflags.android.core.ui.theme.PlatinumPassColor
import com.sixflags.android.core.ui.theme.RedPassColor
import com.sixflags.android.core.ui.theme.SpeedyPassColor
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

@Composable
fun PassCard(
    modifier: Modifier = Modifier,
    passColor: PassColorUiModel,
    cornerRadius: Dp = RadiusLarge,
    contentPadding: PaddingValues = PaddingValues(SpacingLarge),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var gradientOffset by remember { mutableStateOf(Offset(0F, 0F)) }
    RoundedBox(
        modifier = modifier,
        backgroundImage = passColor.getBackgroundImageColor(),
        backgroundColor = passColor.asBackgroundColor(),
        paddingValues = PaddingValues(),
        onClick = onClick,
        radius = cornerRadius,
    ) {
        Column(
            modifier = Modifier
                .onGloballyPositioned { gradientOffset = it.boundsInParent().topRight }
                .fillMaxWidth()
                .background(passColor.asRadiantColors())
                .padding(contentPadding),
            content = content,
        )
    }
}

private fun PassColorUiModel.asBackgroundColor(): Color {
    return when (this) {
        GOLD -> ColorText.copy(alpha = ALPHA_20).compositeOver(GoldPassColor)
        PLATINUM, SILVER -> ColorText.copy(alpha = ALPHA_20).compositeOver(PlatinumPassColor)
        DIAMOND, PRESTIGE -> White.copy(alpha = ALPHA_10).compositeOver(DiamondPassColor)
        RED -> White.copy(alpha = ALPHA_10).compositeOver(RedPassColor)
        GROUP, LEGACY -> White.copy(alpha = ALPHA_20).compositeOver(OtherPassColor)
        OTHER -> ColorText.copy(alpha = ALPHA_20).compositeOver(OtherPassColor)
        SPEEDY -> ColorText.copy(alpha = ALPHA_20).compositeOver(SpeedyPassColor)
        DINING -> ColorText.copy(alpha = ALPHA_20).compositeOver(DiningPassColor)
        FRIGHT_FEST -> White.copy(alpha = ALPHA_10).compositeOver(DiamondPassColor)
    }
}

@DrawableRes
fun PassColorUiModel.getBackgroundImageColor(): Int? {
    return when (this) {
        SILVER, PLATINUM -> R.drawable.silver_background
        GOLD -> R.drawable.gold_background
        PRESTIGE, FRIGHT_FEST, DIAMOND -> R.drawable.prestige_background
        RED, GROUP, OTHER, SPEEDY, DINING, LEGACY -> null
    }
}

fun PassColorUiModel.asRadiantColors(): Color {
    return when (this) {
        GOLD -> ColorText.copy(alpha = ALPHA_20).compositeOver(GoldPassColor)
        PLATINUM, SILVER -> ColorText.copy(alpha = ALPHA_20).compositeOver(PlatinumPassColor)
        DIAMOND, FRIGHT_FEST, PRESTIGE -> White.copy(alpha = ALPHA_10).compositeOver(DiamondPassColor)
        RED -> White.copy(alpha = ALPHA_10).compositeOver(RedPassColor)
        GROUP, OTHER, LEGACY -> OtherPassColor
        SPEEDY -> ColorText.copy(alpha = ALPHA_20).compositeOver(SpeedyPassColor)
        DINING -> ColorText.copy(alpha = ALPHA_20).compositeOver(DiningPassColor)
    }
}

@Preview
@Composable
private fun PassCard_Preview() {
    Column {
        PassCard(passColor = RED) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                textAlign = TextAlign.Center,
                text = "Some content",
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        PassCard(passColor = OTHER) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                textAlign = TextAlign.Center,
                text = "Some content",
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        PassCard(passColor = SPEEDY) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                textAlign = TextAlign.Center,
                text = "Some Speedy content",
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        PassCard(passColor = DINING) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                textAlign = TextAlign.Center,
                text = "Some Dinning content",
            )
        }
    }
}
