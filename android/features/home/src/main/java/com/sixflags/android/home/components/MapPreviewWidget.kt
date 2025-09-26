package com.sixflags.android.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.contentlist.TooltipWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_70
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.ParkMapContainerHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.home.R

@Composable
fun MapPreviewWidget(
    bannerText: String,
    mapThumbnailUrl: String,
    shouldShowPopup: Boolean,
    onDismissPopup: () -> Unit,
    onClickOpen: () -> Unit,
    displayOverlay: Boolean,
) {
    RoundedBox(
        modifier = Modifier.height(ParkMapContainerHeight),
        paddingValues = PaddingValues(Zero),
    ) {
        if (mapThumbnailUrl.isNotEmpty()) {
            RemoteImage(
                modifier = Modifier.fillMaxSize(),
                imageUrl = mapThumbnailUrl,
            )
        } else {
            ImageLoadingPlaceholder()
        }

        if (displayOverlay) {
            Box(
                modifier = Modifier
                    .background(ColorSecondary.copy(alpha = ALPHA_70))
                    .fillMaxSize(),
            )
        }

        if (shouldShowPopup) {
            TooltipWidget {
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar),
                    contentDescription = null,
                    tint = PrimaryNavyBlue,
                )
                HorizontalSpacer(size = SpacingXSmall)
                SixflagsText.Button(
                    modifier = Modifier.weight(ONE),
                    text = bannerText,
                    textColor = PrimaryNavyBlue,
                )
                Icon(
                    modifier = Modifier
                        .padding(SpacingXXXSmall)
                        .clickable(onClick = onDismissPopup),
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = null,
                    tint = PrimaryNavyBlue,
                )
            }
        }
        GoToMapPill(onClick = onClickOpen)
    }
}

@Composable
private fun ImageLoadingPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shimmerBackground(),
    )
}

@Composable
private fun BoxScope.GoToMapPill(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(SpacingNormal)
            .align(Alignment.BottomEnd),
    ) {
        PillButton(onClick = onClick) {
            SixflagsText.Pill(
                text = stringResource(id = R.string.Action_OpenMap).uppercase(),
                textColor = PrimaryNavyBlue,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_forward_small),
                tint = PrimaryNavyBlue,
                contentDescription = null,
            )
        }
    }
}
