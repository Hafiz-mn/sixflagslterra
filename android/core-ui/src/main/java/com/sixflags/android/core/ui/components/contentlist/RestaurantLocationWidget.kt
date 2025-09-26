package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.sixflags.android.core.ui.LocationPermissionState
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.TertiaryLight

@Composable
fun RestaurantLocationWidget(
    modifier: Modifier = Modifier,
    isRestaurantSponsored: Boolean,
    message: String,
    onClick: () -> Unit,
    dismissLocationNotice: () -> Unit,
    isLocationEnabled: Boolean,
    locationPermissionState: LocationPermissionState,
) {
    val innerModifier = if (isRestaurantSponsored) {
        modifier
            .background(White)
            .padding(top = SpacingNormal)
    } else {
        modifier
            .clip(RoundedCornerShape(topStart = RadiusLarge, topEnd = RadiusLarge))
            .background(White)
    }

    Column(
        modifier = innerModifier
            .padding(SpacingNormal)
            .clickable {
                if (isLocationEnabled) {
                    onClick()
                }
            },
    ) {
        TooltipWidget(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = TertiaryLight,
            onClick = { locationPermissionState.launchRequest() },
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_location),
                contentDescription = null,
                tint = ColorPrimary,
            )
            HorizontalSpacer(size = Dimens.PaddingHalf)
            ToolTipMessageWidget(
                isLocationEnabled = isLocationEnabled,
                message = message,
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.clickable { dismissLocationNotice() },
            )
        }
        VerticalSpacer(size = SpacingNormal)
    }
}

@Composable
private fun RowScope.ToolTipMessageWidget(
    isLocationEnabled: Boolean,
    message: String,
) {
    if (!isLocationEnabled) {
        val highlightText =
            stringResource(R.string.RestaurantMenu_LocationToast_ButtonText)
        val startIndex = message.lowercase().indexOf(highlightText)
        val endIndex = startIndex + highlightText.length
        val annotatedText = AnnotatedString(
            text = message,
            spanStyles = listOf(
                AnnotatedString.Range(
                    item = SpanStyle(color = ColorSecondary),
                    start = startIndex,
                    end = endIndex,
                ),
            ),
        )
        SixflagsText.Button(
            modifier = Modifier.weight(ONE),
            annotatedText = annotatedText,
            text = "",
        )
    } else {
        SixflagsText.Body(
            text = message,
            modifier = Modifier
                .padding(
                    start = SpacingXXXSmall,
                    end = SpacingNormal,
                )
                .weight(ONE),
        )
    }
}
