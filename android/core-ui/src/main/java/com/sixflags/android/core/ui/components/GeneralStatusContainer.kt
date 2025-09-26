package com.sixflags.android.core.ui.components

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.utils.BarcodeGenerator

@Composable
fun GeneralStatusContainer(
    modifier: Modifier = Modifier,
    @StringRes title: Int? = null,
    @StringRes text: Int,
    @StringRes buttonText: Int? = null,
    shouldShowBarcode: Boolean = false,
    barcodeMediaNumber: String = "",
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusLarge))
            .background(PastelGreen)
            .padding(SpacingNormal),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_info_transparent),
            contentDescription = null,
            tint = ColorPrimary,
        )
        title?.let {
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsText.Body(
                text = stringResource(id = it),
                textColor = ColorPrimary,
                textSize = TextSizeLarge,
            )
        }
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.BodySemiBold(
            text = stringResource(id = text),
            textColor = Tertiary,
            textSize = TextSizeSmall,
        )

        if (shouldShowBarcode) {
            VerticalSpacer(size = SpacingXXXSmall)
            BarCodeCard(mediaNumber = barcodeMediaNumber)
        }

        buttonText?.let {
            VerticalSpacer(size = SpacingNormal)
            SixflagsButton.Primary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = buttonText),
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun ColumnScope.BarCodeCard(mediaNumber: String) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(Dimens.RadiusLarge))
            .padding(horizontal = SpacingNormal, vertical = Dimens.SpacingXXLarge),
    ) {
        val barcodeWidth = maxWidth.toPx()
        val barcodeHeight = barcodeWidth * UiConstants.PASS_BARCODE_HEIGHT_RATIO

        LaunchedEffect(key1 = mediaNumber, key2 = maxWidth) {
            bitmap = BarcodeGenerator.getBarcodeBitmap(
                content = mediaNumber,
                width = barcodeWidth.toInt(),
                height = barcodeHeight.toInt(),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                modifier = Modifier
                    .width(barcodeWidth.toDp())
                    .height(barcodeHeight.toDp()),
                painter = rememberAsyncImagePainter(model = bitmap),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
            )

            VerticalSpacer(SpacingXXXSmall)

            SixflagsText.S4(
                text = mediaNumber,
                textSize = TextSizeSmall,
                letterSpacing = Dimens.LetterSpacingLarge,
            )
        }
    }
}

@Preview
@Composable
fun SpeedyStatusContainer_Preview() {
    GeneralStatusContainer(
        title = R.string.SpeedyPass_BottomSheet_Alert_Title,
        text = R.string.SpeedyPass_BottomSheet_Alert_Content,
        buttonText = R.string.SpeedyPass_BottomSheet_Upload_CTA,
    ) {
    }
}
