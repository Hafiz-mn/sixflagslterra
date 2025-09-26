package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.IconMedium
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryLightBlue

@Composable
fun WayFindingPill(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .size(ButtonHeight)
            .clip(CircleShape)
            .background(TertiaryLightBlue)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painterResource(id = R.drawable.ic_wayfinding),
            contentDescription = stringResource(id = R.string.General_Close_ContentDesc),
            tint = PrimaryNavyBlue,
            modifier = Modifier
                .align(Center)
                .size(IconMedium),
        )
    }
}

@Composable
fun WayFindingButton(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    onClick: () -> Unit,
) {
    SixflagsButton.Secondary(
        text = stringResource(id = R.string.Action_GetDirections),
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        isEnabled = isEnabled,
        leadingIcon = R.drawable.ic_get_directions,
    )
}

@Preview
@Composable
fun WayFindingButtonPreview() {
    WayFindingButton(
        onClick = {},
    )
}
