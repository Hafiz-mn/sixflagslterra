package com.sixflags.android.passes.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.asRadiantColors
import com.sixflags.android.core.ui.components.getBackgroundImageColor
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.core.UiConstants.PASS_BARCODE_HEIGHT_RATIO
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.passes.R
import com.sixflags.android.passes.utils.BarcodeGenerator
import com.sixflags.kmp.passes.presentation.model.PassUiModel
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType.MEMBERSHIP
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType.SEASON

@Composable
fun MyNewPassCard(
    modifier: Modifier = Modifier,
    pass: PassUiModel,
    onRemovePassClick: (folioId: String) -> Unit,
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(size = RadiusLarge))
            .background(White),
    ) {
        MyNewPassCard(
            passContent = {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = pass.passColor.asRadiantColors(),
                            shape = RoundedCornerShape(topStart = SpacingLarge),
                        )
                        .then(
                            pass.passColor
                                .getBackgroundImageColor()
                                ?.let {
                                    Modifier.paint(
                                        painterResource(id = it),
                                        contentScale = ContentScale.FillBounds,
                                    )
                                } ?: Modifier,
                        ),
                ) {
                    Image(
                        modifier = modifier
                            .fillMaxWidth()
                            .aspectRatio(UiConstants.SIXFLAGS_ICON_RATIO),
                        painter = painterResource(id = R.drawable.ic_logo_six_flags_shadow),
                        contentDescription = null,
                    )
                    VerticalSpacer(size = SpacingNormal)
                    SixflagsText.Body(
                        modifier = Modifier.padding(horizontal = SpacingXXXSmall),
                        textAlign = TextAlign.Center,
                        text = pass.passName.uppercase(),
                        textColor = White,
                        textSize = TextSizeLarge,
                        maxLines = 2,
                        textStyle = TextStyle(
                            shadow = Shadow(
                                color = Black,
                                offset = Offset(x = 2.0f, y = 3.0f),
                                blurRadius = 3f,
                            ),
                        ),
                    )
                    VerticalSpacer(size = SpacingNormal)
                }
            },
            barcodeContent = {
                BarCodeNewCard(mediaNumber = pass.mediaNumber, pass.ownerName)
                MediaNumberRow(mediaNumber = pass.mediaNumber)
            },
            footerContent = footerContent,
        )
        if (pass.passType != SEASON && pass.passType != MEMBERSHIP) {
            Box(
                modifier =
                Modifier
                    .clip(
                        RoundedCornerShape(RadiusLarge),
                    )
                    .clickable { onRemovePassClick(pass.folioId) },
            )
            Row(
                modifier = Modifier.padding(horizontal = SpacingXXXSmall, vertical = SpacingNormal),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Image(
                    modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(White)
                        .padding(SpacingXXXSmall)
                        .clickable { onRemovePassClick(pass.folioId) },
                    painter = painterResource(id = R.drawable.ic_bin),
                    contentDescription = null,
                )
            }
        }
    }
}

@Composable
fun MyNewPassCard(
    passContent: @Composable ColumnScope.() -> Unit = {},
    barcodeContent: @Composable ColumnScope.() -> Unit = {},
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    Column {
        passContent()
        barcodeContent()
        footerContent()
    }
}

@Composable
private fun ColumnScope.BarCodeNewCard(mediaNumber: String, ownerName: String) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    BoxWithConstraints(
        modifier =
        Modifier
            .align(CenterHorizontally)
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = SpacingXXLarge, vertical = SpacingXXLarge),
    ) {
        val barcodeWidth = maxWidth.toPx()
        val barcodeHeight = barcodeWidth * PASS_BARCODE_HEIGHT_RATIO

        LaunchedEffect(key1 = mediaNumber, key2 = maxWidth) {
            bitmap =
                BarcodeGenerator.getBarcodeBitmap(
                    content = mediaNumber,
                    width = barcodeWidth.toInt(),
                    height = barcodeHeight.toInt(),
                )
        }

        Column(
            horizontalAlignment = CenterHorizontally,
        ) {
            SixflagsText.BodySemiBold(
                text = ownerName,
                textColor = Black,
                textSize = TextSizeMedium,
                letterSpacing = LetterSpacingSmall,
            )
            VerticalSpacer(SpacingXSmall)
            Image(
                modifier =
                Modifier
                    .width(barcodeWidth.toDp())
                    .height(barcodeHeight.toDp()),
                painter = rememberAsyncImagePainter(model = bitmap),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
            )
        }
    }
}

@Composable
private fun MediaNumberRow(mediaNumber: String) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val copiedText = stringResource(id = R.string.MyPasses_Notification_CopiedToClipboard)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White),
        horizontalArrangement = Arrangement.Center,
    ) {
        SixflagsText.S4(
            text = mediaNumber,
            textColor = Black,
            textSize = TextSizeDefault,
        )
        HorizontalSpacer(size = SpacingXXXXSmall)
        Icon(
            modifier =
            Modifier.clickable {
                Toast.makeText(context, copiedText, Toast.LENGTH_SHORT).show()
                clipboardManager.setText(AnnotatedString(mediaNumber))
            },
            painter = painterResource(id = R.drawable.ic_copy),
            contentDescription = null,
            tint = Black,
        )
    }
}

@Preview
@Composable
private fun MyNewPassCard_Preview() {
    MyNewPassCard(
        pass =
        PassUiModel(
            ownerName = "Andrew Reynolds",
            passName = "2023 Gold Pass",
            mediaNumber = "01234567890123456789",
            expiryDate = "01/01/2024",
            passColor = com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD,
            folioId = "1234",
            showUpdatedPill = false,
            hasSpeedyAssociated = true,
            passType = SEASON,
            dataForms = emptyList(),
            speedyRedeemableId = "785875786",
            isFolioActive = true,
            isExpired = true,
            isUsed = false,
            isNewPass = true,
            hasBenefitsToShow = true,
        ),
        onRemovePassClick = {},
        footerContent = {},
    )
}
