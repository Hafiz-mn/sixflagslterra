package com.sixflags.android.features.dining.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.dining.R
import com.sixflags.kmp.utils.UiTags.Orders.ORDER_STATUS_TOAST

@Composable
fun StatusContainer(
    modifier: Modifier = Modifier,
    status: String,
) {
    Row(
        modifier = modifier
            .tag(ORDER_STATUS_TOAST)
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusLarge))
            .background(PastelGreen)
            .padding(SpacingNormal),
        verticalAlignment = CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_dining_pass),
            contentDescription = null,
            tint = TertiaryDarkGreen,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        SixflagsText.Button(
            text = status,
            textColor = TertiaryDarkGreen,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun StatusContainer_Preview() {
    StatusContainer(status = "Order In Progress")
}
