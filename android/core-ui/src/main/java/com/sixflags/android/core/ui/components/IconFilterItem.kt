package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens.IconXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.Dimens.iconFilterBackgroundSize
import com.sixflags.android.core.ui.theme.Dimens.iconFilterBorderWidth
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryLight

@Composable
fun IconFilterItem(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
) {
    IconFilterItem(
        modifier = modifier,
        label = label,
        isSelected = isSelected,
        icon = {
            Image(
                modifier = Modifier
                    .size(IconXLarge),
                painter = painterResource(id = icon),
                contentDescription = null,
            )
        },
        onClick = onClick,
    )
}

@Composable
fun AnimatedIconFilterItem(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    @RawRes animResId: Int,
    onClick: () -> Unit,
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(animResId),
    )

    val progress by animateLottieCompositionAndRestartOnPlayback(
        composition = composition,
        isPlaying = isSelected,
        iterations = LottieConstants.IterateForever,
    )

    IconFilterItem(
        modifier = modifier,
        label = label,
        isSelected = isSelected,
        icon = {
            LottieAnimation(
                modifier = Modifier.fillMaxSize(),
                composition = composition,
                progress = { progress },
            )
        },
        onClick = onClick,
    )
}

@Composable
fun IconFilterItem(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconFilterBackgroundSize)
                .border(
                    width = iconFilterBorderWidth,
                    color = if (isSelected) PrimaryNavyBlue else Color.Transparent,
                    shape = CircleShape,
                )
                .padding(if (isSelected) SpacingXXXSmall else Zero)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .background(color = TertiaryLight),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.Body(text = label)
    }
}
