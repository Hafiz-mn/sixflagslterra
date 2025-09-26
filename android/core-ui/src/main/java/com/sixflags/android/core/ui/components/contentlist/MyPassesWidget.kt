package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection.Ltr
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.kmp.utils.UiTags.Home.MY_PASSES
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal as SpacingNormal1

@Suppress("detekt:UnusedParameter")
@Composable
fun MyPassesWidget(
    modifier: Modifier = Modifier,
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    passCount: Int,
    onClick: () -> Unit,
    upgradePass: () -> Unit,
    buyAnotherPass: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        modifier = modifier,
    ) { contentPadding ->
        MyPassesCard(
            modifier =
            Modifier
                .padding(horizontal = contentPadding.calculateStartPadding(Ltr))
                .tag(MY_PASSES),
            passCount = passCount,
            onClick = onClick,
        )
        // TODO: Uncomment once the upgrade passes feature is ready to deploy
//        UpgradePassWidget(
//            modifier = Modifier.padding(horizontal = contentPadding.calculateStartPadding(Ltr)),
//            upgradePass = upgradePass,
//            buyAnotherPass = buyAnotherPass
//        )
    }
}

@Composable
private fun UpgradePassWidget(
    modifier: Modifier,
    upgradePass: () -> Unit,
    buyAnotherPass: () -> Unit,
) {
    Column(modifier = modifier) {
        VerticalSpacer(OneDp)
        UpgradePassCard(
            upgradePass = upgradePass,
        )
        VerticalSpacer(SpacingNormal1)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.Home_BuyAnotherPass_CTA),
            leadingIcon = R.drawable.ic_ticket,
            onClick = buyAnotherPass,
        )
    }
}

@Preview
@Composable
private fun MyPassesWidget_Preview() {
    MyPassesWidget(
        isStartBlock = true,
        isEndBlock = true,
        passCount = 3,
        onClick = {},
        upgradePass = {},
        buyAnotherPass = {},
    )
}
