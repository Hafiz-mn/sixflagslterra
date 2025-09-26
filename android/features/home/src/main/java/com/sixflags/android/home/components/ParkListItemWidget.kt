package com.sixflags.android.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ImageListItem
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import com.sixflags.kmp.utils.UiTags.ParkList.PARK_NAME
import com.sixflags.kmp.utils.UiTags.ParkList.PARK_REGION

@Composable
internal fun ParkListItemWidget(
    modifier: Modifier = Modifier,
    park: SelectParkUiModel,
    onClick: (() -> Unit)? = null,
) {
    ImageListItem(
        imageUrl = park.parkImageUrl,
        onClick = onClick,
        includeCaret = false,
        isSavannahPark = park.parkId == SAVANNAH_PARK_ID,
    ) { innerModifier ->
        Column(innerModifier) {
            if (park.distanceText != null) {
                CaptionText(text = park.distanceText!!)
                VerticalSpacer(size = SpacingXXXXSmall)
            }
            SixflagsText.H5(
                modifier = modifier.tag(PARK_NAME),
                text = park.name,
                textSize = TextSizeLarge,
                textColor = ColorPrimary,
            )
            VerticalSpacer(size = SpacingXXXXSmall)
            CaptionText(
                modifier = Modifier.tag(PARK_REGION),
                text = park.locationText,
            )
        }
    }
}

@Composable
private fun CaptionText(modifier: Modifier = Modifier, text: String) {
    SixflagsText.Caption(
        modifier = modifier,
        text = text,
        textColor = Tertiary,
    )
}

@Preview
@Composable
private fun ParkListItemWidget_Preview() {
    ParkListItemWidget(
        park = SelectParkUiModel(
            parkId = 1,
            name = "Six Flags Great Adventure",
            distanceText = "21.9 miles away",
            locationText = "Jackson, NJ",
            parkImageUrl = "",
            isWaterPark = false,
            latitude = 0.0,
            longitude = 0.0,
        ),
        onClick = {},
    )
}

const val SAVANNAH_PARK_ID = 50
