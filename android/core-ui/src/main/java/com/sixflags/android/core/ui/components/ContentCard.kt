package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.Dimens.ContentCardDefaultImageHeight
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.kmp.utils.UiTags.Common.CARD_THUMBNAIL_IMAGE

/**
 * Created by dara on 14/02/2023.
 */
@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    imageUrl: String,
    imageHeight: Dp = ContentCardDefaultImageHeight,
    imageCaption: (@Composable () -> Unit) = {},
    imageBottomCaption: (@Composable () -> Unit) = {},
    contentBody: @Composable () -> Unit = {},
    sponsor: @Composable () -> Unit = {},
) {
    Card(
        elevation = ElevationDefault,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RadiusLarge),
        backgroundColor = ColorBackground,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Box {
                sponsor()
            }
            Box {
                RemoteImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight)
                        .tag(CARD_THUMBNAIL_IMAGE),
                    imageUrl = imageUrl,
                )
                imageCaption()
                Column(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = RadiusLarge,
                                topEnd = RadiusLarge,
                            ),
                        )
                        .background(White)
                        .align(BottomCenter),
                ) {
                    imageBottomCaption()
                }
            }
            contentBody()
        }
    }
}

@Preview
@Composable
private fun ContentCard_Preview() {
    ContentCard(imageUrl = "")
}
