package com.sixflags.android.passes.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Alignment.Companion.Top
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PASS_BARCODE_HEIGHT_RATIO
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.ExpiredPillColor
import com.sixflags.android.core.ui.theme.SecondaryYellow
import com.sixflags.android.passes.R
import com.sixflags.android.passes.utils.BarcodeGenerator
import com.sixflags.kmp.passes.presentation.model.PassUiModel
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType.MEMBERSHIP
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType.SEASON

@Composable
fun MyPassCard(
    modifier: Modifier = Modifier,
    pass: PassUiModel,
    onRemovePassClick: (folioId: String) -> Unit,
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    Box {
        MyPassCard(
            modifier = modifier,
            passColor = pass.passColor,
            showUpdatedPill = pass.showUpdatedPill,
            ownerName = pass.ownerName,
            passName = pass.passName,
            barcodeContent = {
                BarCodeCard(mediaNumber = pass.mediaNumber)
                VerticalSpacer(size = SpacingLarge)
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
                // ExpiredPill()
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
fun GamingHousePassCard(
    modifier: Modifier = Modifier,
    ownerName: String,
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    MyPassCard(
        modifier = modifier,
        passColor = com.sixflags.kmp.core.ui.model.PassColorUiModel.RED,
        showUpdatedPill = false,
        ownerName = ownerName,
        passName = stringResource(R.string.MyPasses_TicketContent_Name),
        barcodeContent = {
            Image(
                modifier = Modifier.align(CenterHorizontally),
                painter = painterResource(id = R.drawable.ic_gaming_house_code),
                contentDescription = null,
            )

            VerticalSpacer(SpacingXLarge)

            SixflagsText.Caption(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.MyPasses_TicketContent_PresentedBy),
                textColor = White,
                textAlign = TextAlign.Center,
            )

            VerticalSpacer(SpacingXXXXSmall)

            Image(
                modifier = Modifier.align(CenterHorizontally),
                painter = painterResource(id = R.drawable.ic_coca_cola),
                contentDescription = null,
            )
        },
        footerContent = footerContent,
    )
}

@Composable
fun MyPassCard(
    modifier: Modifier = Modifier,
    passColor: com.sixflags.kmp.core.ui.model.PassColorUiModel,
    showUpdatedPill: Boolean,
    ownerName: String,
    passName: String,
    barcodeContent: @Composable ColumnScope.() -> Unit = {},
    footerContent: @Composable ColumnScope.() -> Unit = {},
) {
    com.sixflags.android.core.ui.components.PassCard(
        modifier = modifier,
        passColor = passColor,
    ) {
        if (showUpdatedPill) {
            UpdatedPill()
        } else {
            VerticalSpacer(size = SpacingLarge)
        }
        SixflagsText.H6(
            text = ownerName.uppercase(),
            textColor = White,
            letterSpacing = LetterSpacingTwentyPercent,
        )
        SixflagsText.H4(
            text = passName,
            textColor = White,
            maxLines = 2,
        )
        VerticalSpacer(size = SpacingLarge)
        barcodeContent()
        footerContent()
    }
}

@Composable
private fun ColumnScope.UpdatedPill() {
    PillButton(
        modifier =
        Modifier
            .align(End)
            .padding(top = SpacingLarge, end = SpacingLarge),
        backgroundColor = SecondaryYellow,
    ) {
        SixflagsText.BodySemiBold(
            text = stringResource(id = R.string.MyPasses_Pill_Updated),
        )
    }
}

@Composable
private fun RowScope.ExpiredPill() {
    PillButton(
        modifier =
        Modifier
            .align(Top),
        backgroundColor = ExpiredPillColor,
    ) {
        SixflagsText.BodySemiBold(
            text = "Expired", // todo localise
            textColor = White,
        )
    }
}

@Composable
private fun ColumnScope.BarCodeCard(mediaNumber: String) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    BoxWithConstraints(
        modifier =
        Modifier
            .align(CenterHorizontally)
            .fillMaxWidth()
            .background(White, RoundedCornerShape(RadiusLarge))
            .padding(horizontal = SpacingNormal, vertical = SpacingXXLarge),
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
            Image(
                modifier =
                Modifier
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
                letterSpacing = LetterSpacingTwentyPercent,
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
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Center,
    ) {
        SixflagsText.S4(
            text = mediaNumber,
            textColor = White,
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
            tint = White,
        )
    }
}

@Preview
@Composable
private fun MyPassCard_Preview() {
    MyPassCard(
        pass =
        PassUiModel(
            ownerName = "Andrew Reynolds",
            passName = "2023 Gold Pass",
            mediaNumber = "01234567890123456789",
            expiryDate = "01/01/2024",
            passColor = com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD,
            folioId = "1234",
            showUpdatedPill = true,
            hasSpeedyAssociated = true,
            passType = PassType.SEASON,
            dataForms = emptyList(),
            speedyRedeemableId = "785875786",
            isFolioActive = true,
            isExpired = true,
            isUsed = false,
            isNewPass = true,
            hasBenefitsToShow = false,
        ),
        onRemovePassClick = {},
    )
}

@Preview
@Composable
private fun MyPassCard_Ticket_Preview() {
    GamingHousePassCard(
        ownerName = "Andrew Reynolds",
    )
}
