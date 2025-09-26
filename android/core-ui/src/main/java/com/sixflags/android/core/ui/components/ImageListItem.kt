package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter.Companion.colorMatrix
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ListItemThumbSize
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.utils.UiTags.Common.CARD_THUMBNAIL_IMAGE
import com.sixflags.kmp.utils.UiTags.Common.VIEW_MORE

@Composable
fun ImageListItem(
    modifier: Modifier = Modifier,
    imageUrl: String?,
    onClick: (() -> Unit)?,
    includeCaret: Boolean = true,
    isGrayscale: Boolean = false,
    isSavannahPark: Boolean = false,
    content: @Composable RowScope.(Modifier) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(SpacingLarge),
        verticalAlignment = Alignment.Top,
    ) {
        if (imageUrl != null) {
            RemoteImage(
                modifier = Modifier
                    .clip(RoundedCornerShape(RadiusLarge))
                    .size(ListItemThumbSize)
                    .tag(CARD_THUMBNAIL_IMAGE),
                imageUrl = imageUrl,
                colorFilter = if (isGrayscale) colorMatrix(grayscaleColorMatrix) else null,
            )
        } else {
            if (isSavannahPark) {
                Image(
                    modifier = Modifier
                        .clip(RoundedCornerShape(RadiusLarge))
                        .size(ListItemThumbSize)
                        .tag(CARD_THUMBNAIL_IMAGE),
                    contentDescription = null,
                    painter = painterResource(R.drawable.savannah),
                    contentScale = ContentScale.Crop,
                    colorFilter = if (isGrayscale) colorMatrix(grayscaleColorMatrix) else null,
                )
            }
        }

        HorizontalSpacer(PaddingDefault)
        content(Modifier.weight(ONE))
        if (includeCaret) {
            HorizontalSpacer(PaddingDefault)
            Icon(
                modifier = Modifier
                    .align(CenterVertically)
                    .tag(VIEW_MORE),
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
        }
    }
}

@Preview
@Composable
private fun ImageListItem_Preview() {
    ImageListItem(imageUrl = "", onClick = {}, includeCaret = true) { modifier ->
        Column(
            modifier = modifier,
        ) {
            SixflagsText.S5(
                text = "Some Title",
                textColor = ColorPrimary,
            )
            VerticalSpacer(SpacingXXXXSmall)
            SixflagsText.Caption(
                text = "Some Caption",
                textColor = Tertiary,
            )
        }
    }
}

private val grayscaleColorMatrix = ColorMatrix().apply { setToSaturation(0F) }
