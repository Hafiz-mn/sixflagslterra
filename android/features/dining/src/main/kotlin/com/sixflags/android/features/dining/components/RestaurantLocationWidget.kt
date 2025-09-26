package com.sixflags.android.features.dining.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.sixflags.android.core.ui.LocationPermissionState
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.TooltipWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.TertiaryLight

@Suppress("LongMethod")
@Composable
fun RestaurantLocationWidget(
    modifier: Modifier = Modifier,
    message: String?,
    onClick: () -> Unit,
    dismissLocationNotice: () -> Unit,
    isLocationEnabled: Boolean,
    locationPermissionState: LocationPermissionState,
) {
    Column(
        modifier = modifier
            .padding(Dimens.SpacingNormal)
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
            message?.let {
                if (!isLocationEnabled) {
                    val highlightText =
                        stringResource(R.string.RestaurantMenu_LocationToast_ButtonText)
                    val startIndex = it.lowercase().indexOf(highlightText)
                    val endIndex = startIndex + highlightText.length
                    val annotatedText = AnnotatedString(
                        text = it,
                        spanStyles = listOf(
                            AnnotatedString.Range(
                                item = SpanStyle(color = ColorSecondary),
                                start = startIndex,
                                end = endIndex,
                            ),
                        ),
                    )
                    SixflagsText.Button(
                        modifier = Modifier.weight(1F),
                        annotatedText = annotatedText,
                        text = "",
                    )
                } else {
                    SixflagsText.Body(
                        text = it,
                        modifier = Modifier
                            .padding(
                                start = Dimens.SpacingXXXSmall,
                                end = Dimens.SpacingNormal,
                            )
                            .weight(UiConstants.ONE),
                    )
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.clickable { dismissLocationNotice() },
            )
        }
        VerticalSpacer(size = Dimens.SpacingNormal)
    }
}
