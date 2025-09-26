package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconMedium
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryLightBlue

@Composable
fun DismissButton(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = modifier
            .size(IconMedium)
            .clip(CircleShape)
            .background(TertiaryLightBlue)
            .clickable(onDismiss),
    ) {
        Icon(
            painterResource(id = R.drawable.ic_close),
            contentDescription = stringResource(id = R.string.General_Close_ContentDesc),
            tint = PrimaryNavyBlue,
            modifier = Modifier
                .align(Alignment.Center)
                .size(Dimens.IconSmall),
        )
    }
}
