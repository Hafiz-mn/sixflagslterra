package com.sixflags.android.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.TICKET_BOX_RATIO_SALES
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium

/**
 * Created by dara on 09/02/2023.
 */
@Composable
fun TicketPassesCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    RoundedBox(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .aspectRatio(TICKET_BOX_RATIO_SALES),
        ),
        paddingValues = PaddingValues(),
        backgroundColor = Transparent,
        onClick = onClick,
    ) {
        Image(
            painter = painterResource(id = R.drawable.passes_banner),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Column(
            modifier = Modifier
                .padding(SpacingLarge)
                .fillMaxSize(),
        ) {
            SixflagsText.H5(
                text = stringResource(id = R.string.AwayFromPark_TicketBlockContent_Title),
                textColor = White,
                textSize = TextSizeMedium,
            )
            Spacer(Modifier.height(Dimens.SpacingXXXSmall))
            Row {
                SixflagsText.Body(
                    text = stringResource(id = R.string.AwayFromPark_TicketBlockContent_Caption),
                    textColor = White,
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_carret_right),
                    contentDescription = null,
                    tint = White,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TicketCard_Preview() {
    TicketPassesCard(onClick = {})
}
