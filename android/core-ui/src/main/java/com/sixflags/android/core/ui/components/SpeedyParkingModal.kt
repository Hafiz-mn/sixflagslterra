package com.sixflags.android.core.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.contentlist.CarouselWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.DividerSize
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpeedySheetHeight
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.utils.UiTags

@Composable
fun SpeedyParkingModal(
    listFolios: List<SpeedyPassUiModel>,
    navigateToBuySpeedyParking: (mediaNumber: String) -> Unit,
    navigateToUploadSpeedyPass: () -> Unit,
    navigateToBuyDailySpeedyParking: () -> Unit,
    hasSpeedyLogoAccess: Boolean,
    dialogState: DialogState,
) {
    BuySpeedyParkingSheetContent(
        listFolios = listFolios,
        navigateToBuySpeedyParking = navigateToBuySpeedyParking,
        navigateToUploadSpeedyPass = navigateToUploadSpeedyPass,
        navigateToBuyDailySpeedyParking = navigateToBuyDailySpeedyParking,
        hasSpeedyLogoAccess = hasSpeedyLogoAccess,
        dialogState = dialogState,
    )
}

@Suppress("LongMethod")
@Composable
fun BuySpeedyParkingSheetContent(
    listFolios: List<SpeedyPassUiModel>,
    navigateToBuySpeedyParking: (mediaNumber: String) -> Unit,
    navigateToUploadSpeedyPass: () -> Unit,
    navigateToBuyDailySpeedyParking: () -> Unit,
    hasSpeedyLogoAccess: Boolean,
    dialogState: DialogState,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(SpeedySheetHeight)
            .background(Color.White)
            .padding(SpacingNormal)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = CenterHorizontally,
    ) {
        if (hasSpeedyLogoAccess) {
            Image(
                painter = painterResource(id = R.drawable.img_speedy),
                contentDescription = null,
                modifier = Modifier
                    .size(Dimens.CouponListItemMaxHeight),
                contentScale = ContentScale.FillHeight,
            )
        }
        SixflagsText.H4(
            text = stringResource(R.string.SpeedyPass_BottomSheet_CTA),
            textColor = ColorPrimary,
            maxLines = 1,
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.Body(
            modifier = Modifier.align(CenterHorizontally),
            text = stringResource(R.string.SpeedyPass_BottomSheet_Text),
            textColor = Tertiary,
            textSize = TextSizeMedium,
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.Body(
            text = stringResource(R.string.SpeedyPass_BottomSheet_Select_Text),
            textColor = ColorText,
            textSize = TextSizeMedium,
        )
        VerticalSpacer(size = SpacingNormal)
        if (listFolios.isEmpty()) {
            GeneralStatusContainer(
                title = R.string.SpeedyPass_BottomSheet_Alert_Title,
                text = R.string.SpeedyPass_BottomSheet_Alert_Content,
                buttonText = R.string.SpeedyPass_BottomSheet_Upload_CTA,
                onClick = navigateToUploadSpeedyPass,
            )
        } else {
            MySpeedyPassesCarousel(listFolios, navigateToBuySpeedyParking, dialogState)
        }
        VerticalSpacer(size = Dimens.SpacingLarge)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Divider(
                modifier = Modifier
                    .width(DividerSize)
                    .padding(end = SpacingXSmall),
            )
            SixflagsText.Body(
                text = stringResource(R.string.Common_Or_Label),
                textColor = ColorText,
                textSize = TextSizeMedium,
            )
            Divider(
                modifier = Modifier
                    .width(DividerSize)
                    .padding(start = SpacingXSmall),
            )
        }
        VerticalSpacer(size = Dimens.SpacingLarge)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.SpeedyPass_BottomSheet_Daily_CTA),
            onClick = navigateToBuyDailySpeedyParking,
        )
        VerticalSpacer(size = Dimens.SpacingLarge)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MySpeedyPassesCarousel(
    passes: List<SpeedyPassUiModel>,
    navigateToBuySpeedyParking: (mediaNumber: String) -> Unit,
    dialogState: DialogState,
) {
    val pagerState = rememberPagerState { passes.size }

    CarouselWidget(
        contentPadding = PaddingValues(
            0.dp,
        ),
        pageCount = passes.size,
        pagerState = pagerState,
    ) { index ->
        val pass = passes[index]
        MyPassBottomSheetCard(pass = pass, onClick = {
            navigateToBuySpeedyParking(it)
        })
        SpeedyConfirmDialog(dialogState)
    }
}

@Composable
private fun SpeedyConfirmDialog(state: DialogState) {
    when (state) {
        is DialogState.MessageWithActions -> {
            AlertDialog(
                title = { SixflagsText.H5(text = state.title) },
                message = {
                    SixflagsText.Body(
                        textAlign = TextAlign.Center,
                        text = state.message,
                    )
                },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tag(UiTags.Onboarding.CONTINUE_CTA),
                        text = stringResource(id = R.string.CTA_Continue),
                        onClick = { state.primaryAction() },
                    )
                },
                secondaryAction = {
                    SixflagsButton.Secondary(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tag(UiTags.Checkout.CANCEL_REMOVE_ITEM),
                        text = stringResource(id = R.string.Action_Cancel),
                        onClick = { state.secondaryAction() },
                    )
                },
                onDismissed = { state.secondaryAction() },
                showCloseIcon = false,
            )
        }

        else -> {}
    }
}

@Preview
@Composable
fun BuySpeedyParkingSheetContent_Preview() {
    BuySpeedyParkingSheetContent(
        listFolios = listOf(
            SpeedyPassUiModel(
                folioId = "1236464",
                mediaNumber = "#12345678901234567890",
                ownerName = "Legolas",
                passName = "Greenleaf",
                passColor = PassColorUiModel.GOLD,
                hasSpeedy = true,
            ),
        ),
        {},
        {},
        {},
        true,
        DialogState.None,
    )
}
