package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.PaddingHalf
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryLight

@Composable
fun LocationWidget(
    onClick: () -> Unit,
    onClose: () -> Unit,
) {
    RoundedBox(
        backgroundColor = TertiaryLight,
        onClick = onClick,
        paddingValues = PaddingValues(horizontal = PaddingScreen, vertical = PaddingDefault),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_location),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
            HorizontalSpacer(size = PaddingHalf)
            val part1 = stringResource(id = R.string.AwayFromPark_LocationServiceHeader_PartOne)
            val part2 = stringResource(id = R.string.AwayFromPark_LocationServiceHeader_PartTwo)

            val combinedText = "$part1$part2"
            val annotatedText = AnnotatedString(
                text = combinedText,
                spanStyles = getTextStyles(
                    text = combinedText,
                    styleStart = part1.length,
                ),
            )
            SixflagsText.Button(
                modifier = Modifier.weight(1F),
                annotatedText = annotatedText,
                text = "",
            )
            Icon(
                modifier = Modifier
                    .padding(SpacingXXXSmall)
                    .clickable(onClick = onClose),
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
        }
    }
}

@Composable
private fun getTextStyles(
    text: String,
    styleStart: Int,
): List<AnnotatedString.Range<SpanStyle>> {
    return listOf(
        AnnotatedString.Range(
            SpanStyle(color = ColorPrimary),
            start = styleStart,
            end = text.length,
        ),
        AnnotatedString.Range(
            SpanStyle(color = ColorSecondary),
            start = 0,
            end = styleStart,
        ),
    )
}

@Preview
@Composable
private fun LocationWidget_Preview() {
    LocationWidget(onClick = {}, onClose = {})
}
