package com.sixflags.android.passes.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.passes.R

@Composable
fun MyPassesEmptyWidget(
    modifier: Modifier = Modifier,
    buyPassesClicked: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = true,
        titleText = stringResource(id = R.string.MyPasses_Content_PassesHeader),
    ) { contentPadding ->
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(UiConstants.TICKET_BOX_RATIO)
                .padding(contentPadding),
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_tickets_empty),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.SpacingLarge),
            ) {
                SixflagsText.H5(
                    text = stringResource(id = R.string.MyPasses_EmptyState_Header),
                )
                Spacer(Modifier.height(Dimens.SpacingXXXSmall))
                SixflagsText.Body(
                    text = stringResource(id = R.string.MyPasses_EmptyState_Caption),
                )
                VerticalSpacer(weight = UiConstants.ONE)
                SixflagsButton.Primary(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.MyPasses_EmptyState_Action),
                    onClick = buyPassesClicked,
                )
            }
        }
    }
}

@Preview
@Composable
private fun MyPassesEmptyWidget_Preview() {
    MyPassesEmptyWidget(buyPassesClicked = {})
}
