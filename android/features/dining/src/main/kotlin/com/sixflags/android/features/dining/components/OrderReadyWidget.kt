package com.sixflags.android.features.dining.components

import androidx.compose.foundation.layout.Arrangement.SpaceEvenly
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.dining.R
import com.sixflags.kmp.utils.UiTags.Checkout.ORDER_MESSAGE

@Composable
fun OrderReadyWidget() {
    Column {
        Row(
            horizontalArrangement = SpaceEvenly,
            verticalAlignment = CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_clock),
                contentDescription = null,
            )
            HorizontalSpacer(SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                modifier = Modifier.tag(ORDER_MESSAGE),
                text = stringResource(id = R.string.Checkout_OrderReady_Caption),
                textColor = ColorPrimary,
                textSize = TextSizeLarge,
            )
        }
        VerticalSpacer(SpacingXXLarge)
        ColumnDivider()
    }
}

@Preview
@Composable
private fun OrderReadyWidget_Preview() {
    OrderReadyWidget()
}
