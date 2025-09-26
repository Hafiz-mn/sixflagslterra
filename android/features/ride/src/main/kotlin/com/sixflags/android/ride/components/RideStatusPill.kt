package com.sixflags.android.ride.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.ride.extensions.toBackgroundColor
import com.sixflags.android.ride.extensions.toIconRes
import com.sixflags.android.ride.extensions.toIconTint
import com.sixflags.android.ride.extensions.toStringRes
import com.sixflags.android.ride.extensions.toTextColor
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.CLOSED
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.TEMPORARILY_CLOSED_DUE_TO_WEATHER

@Composable
internal fun RideStatusPill(
    modifier: Modifier = Modifier,
    status: RideStatusUiModel,
) {
    Row(
        horizontalArrangement = SpaceBetween,
        verticalAlignment = CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(status.toBackgroundColor())
            .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall),
    ) {
        Icon(
            painter = painterResource(id = status.toIconRes()),
            contentDescription = null,
            tint = status.toIconTint(),
        )
        HorizontalSpacer(SpacingXXXXSmall)
        SixflagsText.BodySemiBold(
            text = stringResource(id = status.toStringRes()),
            textSize = TextSizeSmall,
            textColor = status.toTextColor(),
        )
    }
}

@Preview
@Composable
private fun RideStatusUiModel_Preview() {
    Column {
        RideStatusPill(status = CLOSED)
        VerticalSpacer(SpacingMedium)
        RideStatusPill(status = TEMPORARILY_CLOSED_DUE_TO_WEATHER)
        VerticalSpacer(SpacingMedium)
        RideStatusPill(status = COMING_SOON)
    }
}
