package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale.Companion.FillBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.PassesItemCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.ADD_ON_CARD_RATIO
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.kmp.utils.UiTags.Home.ADD_ON_ITEM

@Composable
fun AddOnCard(
    modifier: Modifier = Modifier,
    passItem: PassesItemCard,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ADD_ON_CARD_RATIO)
            .clip(RoundedCornerShape(RadiusLarge))
            .then(modifier)
            .clickable(onClick = onClick)
            .tag(ADD_ON_ITEM),
    ) {
        Image(
            painter = painterResource(id = passItem.backgroundId),
            modifier = Modifier.fillMaxSize(),
            contentDescription = null,
            contentScale = FillBounds,
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(SpacingNormal),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            SixflagsText.BodySemiBold(
                modifier = Modifier,
                text = stringResource(id = passItem.titleText),
                textColor = passItem.titleColorId,
            )
            PassButtonContent(passItem.subtitleText, passItem.buttonText, onClick)
        }
    }
}

@Composable
private fun PassButtonContent(subtitleCard: Int, buttonText: Int, onClick: () -> Unit) {
    Column {
        SixflagsText.H5(
            modifier = Modifier,
            text = stringResource(id = subtitleCard),
            textColor = Color.White,
        )
        VerticalSpacer(SpacingXXSmall)
        Row {
            SixflagsText.BodySemiBold(
                modifier = Modifier,
                text = stringResource(id = buttonText),
                textColor = Color.White,
            )
            Icon(
                modifier = Modifier.clickable(onClick = onClick),
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
                tint = Color.White,
            )
        }
    }
}

@Preview
@Composable
private fun FlashPassCard_Preview() {
    AddOnCard(passItem = PassesItemCard.POM_VOM_PASS) {}
}
