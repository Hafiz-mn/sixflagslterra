package com.sixflags.android.gaming.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.TooltipWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.launchPermissionSettings
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.features.gaming.R
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.HeaderComponent
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.AT_THE_PARK
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.LOCATION_DISABLED

@Composable
fun SignupHeaderWidget(
    modifier: Modifier = Modifier,
    uiModel: HeaderComponent,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(SpacingLarge),
    ) {
        if (uiModel.locationStatus != AT_THE_PARK) {
            LocationTooltipWidget(locationStatus = uiModel.locationStatus)
            VerticalSpacer(size = SpacingLarge)
        }
        SixflagsText.H4(text = uiModel.title)
        SixflagsText.S5(text = uiModel.date)
        VerticalSpacer(size = SpacingNormal)
        Row {
            Icon(
                painter = painterResource(id = R.drawable.ic_location),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
            HorizontalSpacer(size = SpacingNormal)
            SixflagsText.BodySemiBold(
                text = uiModel.location,
                textColor = Tertiary,
            )
        }
        VerticalSpacer(size = SpacingXXLarge)
        ColumnDivider()
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.S4(
            text = stringResource(id = R.string.Gaming_HeaderCopy_PartOne),
        )
        SixflagsText.Body(
            modifier = Modifier.padding(vertical = SpacingNormal),
            text = stringResource(id = R.string.Gaming_HeaderCopy_PartTwo),
        )
        SixflagsText.S4(
            text = stringResource(id = R.string.Gaming_HeaderCopy_PartThree),
        )
        VerticalSpacer(size = SpacingNormal)
    }
}

@Composable
private fun LocationTooltipWidget(
    locationStatus: LocationStatusUiModel,
) {
    val context = LocalContext.current
    TooltipWidget(
        onClick = if (locationStatus == LOCATION_DISABLED) {
            context::launchPermissionSettings
        } else {
            null
        },
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_location),
            contentDescription = null,
            tint = PrimaryNavyBlue,
        )
        HorizontalSpacer(size = SpacingXXXSmall)

        ShareLocationText(locationDisabled = locationStatus == LOCATION_DISABLED)
    }
}

@Composable
private fun RowScope.ShareLocationText(locationDisabled: Boolean) {
    val annotatedText = if (locationDisabled) {
        val text = stringResource(id = R.string.Gaming_Content_ShareLocation)
        val highlightText = stringResource(id = R.string.Gaming_Content_ShareLocationHighlight)
        val highlightStartIndex = text.lowercase().indexOf(highlightText.lowercase())
        val highlightEndIndex = highlightStartIndex + highlightText.length

        AnnotatedString(
            text = text,
            spanStyles = listOf(
                AnnotatedString.Range(
                    item = SpanStyle(color = ColorSecondary),
                    start = highlightStartIndex,
                    end = highlightEndIndex,
                ),
            ),
        )
    } else {
        AnnotatedString(stringResource(id = R.string.Gaming_Content_LocationAwayFromPark))
    }

    SixflagsText.Button(
        modifier = Modifier.weight(ONE),
        annotatedText = annotatedText,
        text = "",
    )
}

@Preview
@Composable
private fun RegistrationHeaderWidget_Preview() {
    SignupHeaderWidget(
        uiModel = HeaderComponent(
            title = "Coca-Cola Gaming House Event",
            date = "January 14 - February 26",
            location = "Gamer House",
            locationStatus = AT_THE_PARK,
        ),
    )
}
