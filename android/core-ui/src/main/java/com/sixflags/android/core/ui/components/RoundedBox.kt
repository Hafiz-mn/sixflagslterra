package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge

@Composable
fun RoundedBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color = White,
    backgroundImage: Int? = null,
    paddingValues: PaddingValues = PaddingValues(PaddingScreen),
    radius: Dp = RadiusLarge,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius))
            .clickable(onClick = onClick)
            .background(backgroundColor)
            .then(
                backgroundImage?.let {
                    Modifier.paint(
                        painterResource(id = it),
                        contentScale = ContentScale.FillBounds,
                    )
                } ?: Modifier,
            )
            .padding(paddingValues),
        contentAlignment = contentAlignment,
        content = content,
    )
}

@Preview
@Composable
private fun RoundedBox_Preview() {
    RoundedBox(
        backgroundImage = 0,
        paddingValues = PaddingValues(PaddingScreen),
    ) {
        Column {
            SixflagsText.H5(text = stringResource(id = R.string.AwayFromPark_AccessibilityContent_Title))
            SixflagsText.Body(text = stringResource(id = R.string.AwayFromPark_AccessibilityContent_Caption))
        }
    }
}
