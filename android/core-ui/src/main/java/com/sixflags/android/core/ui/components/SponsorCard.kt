package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.IconXLarge
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@Composable
fun SponsorCard(
    modifier: Modifier = Modifier,
    arrangement: Arrangement.Horizontal = Center,
    sponsor: SponsorUiModel,
    shouldAddBottomSpace: Boolean = false,
    shouldShowDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusLarge)),
        verticalAlignment = CenterVertically,
        horizontalArrangement = arrangement,
    ) {
        Box {
            SixflagsText.S4(
                text = sponsor.caption,
                textColor = Tertiary,
            )
        }
        Box {
            RemoteImage(
                modifier = Modifier
                    .width(IconXLarge)
                    .height(IconLarge),
                imageUrl = sponsor.logoUrl,
                scale = Fit,
            )
        }
    }
    Column {
        if (shouldShowDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(White),
            ) {
                ColumnDivider()
            }
        }
        if (shouldAddBottomSpace) {
            VerticalSpacer(size = SpacingNormal)
        }
    }
}

@Preview
@Composable
private fun SponsorCard_Preview() {
    SponsorCard(
        modifier = Modifier,
        sponsor = SponsorUiModel(
            caption = "Produced by ",
            logoUrl = "https://staging-static.6flags.com/wp-content/uploads/Twix-Logo.png",
        ),
    )
}
