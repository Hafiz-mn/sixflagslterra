package com.sixflags.android.passes.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.CircularBox
import com.sixflags.android.core.ui.components.DropDownSelect
import com.sixflags.android.core.ui.components.GeneralStatusContainer
import com.sixflags.android.core.ui.components.GoogleWalletButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SimpleRowItemCard
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_50
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorButtonSecondary
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.PassBenefitItemHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeH6
import com.sixflags.android.core.ui.theme.LightGray
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.core.ui.theme.TertiaryDarkest
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.MyPassCard
import com.sixflags.android.passes.utils.LocalGoogleWalletClient
import com.sixflags.android.passes.utils.asColor
import com.sixflags.android.passes.utils.toDrawableRes
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.service.model.AndroidWalletItem
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.model.DropDownUiModel
import com.sixflags.kmp.passes.presentation.passbenefits.PassBenefitsViewModel
import com.sixflags.kmp.passes.presentation.passbenefits.model.CouponCategoryUiModel
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.ALL_PARK_PASSPORT
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.ATTRACTIONS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.DINING_PASS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.DISCOUNTED_FRIEND
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.FLASH_PASS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.FRIGHT_FEST
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.GATE_ADMISSION
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.GO_KARTS
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitIcon.PARKING
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitListItem
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsAction
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsAction.AddToWallet
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsState
import com.sixflags.kmp.utils.UiTags

@Suppress("detekt:LongMethod")
@Composable
fun PassBenefitsScreen(
    viewModel: PassBenefitsViewModel,
    navigateToCouponList: (String, CouponTypeUiModel, String, Int) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToHomeScreen: () -> Unit,
    navigateBack: () -> Unit,
    isParkHome: Boolean,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val context = LocalContext.current
    val activity = LocalActivity.current
    val googleWalletClient = LocalGoogleWalletClient.current
    LaunchedEffect(key1 = state.deviceWalletItem) {
        if (state.deviceWalletItem != null) {
            val passData = (state.deviceWalletItem as AndroidWalletItem).jsonBody
            googleWalletClient.savePass(passData, activity)
        }
    }
    PassBenefitsScreenContent(
        state = state,
        navigateToCouponList = navigateToCouponList,
        navigateBack = navigateBack,
        navigateToWebView = { url ->
            navigateToWebView(context, url)
        },
        addToWallet = {
            viewModel.onViewAction(AddToWallet)
        },
        isParkHome = isParkHome,
        onRemovePass = {
            viewModel.onViewAction(PassBenefitsAction.DisplayRemovePassDialog(state.pass?.folioId.orEmpty()))
        },
        onParkSelected = {
            viewModel.onViewAction(PassBenefitsAction.ParkSelected(it))
        },
    )
    when (val dialogState = state.dialogState) {
        is DialogState.MessageWithActions -> {
            AlertDialog(
                title = { SixflagsText.S5(text = dialogState.title) },
                message = {
                    SixflagsText.Body(
                        textAlign = TextAlign.Center,
                        text = dialogState.message,
                    )
                },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(id = R.string.Action_OK),
                        onClick = {
                            dialogState.primaryAction()
                        },
                    )
                },
                secondaryAction = {
                    SixflagsButton.Secondary(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .tag(UiTags.Checkout.CANCEL_REMOVE_ITEM),
                        text = stringResource(id = R.string.Action_Cancel),
                        onClick = {
                            dialogState.secondaryAction()
                        },
                    )
                },
                onDismissed = { dialogState.secondaryAction() },
            )
        }

        is DialogState.Message -> {
            AlertDialog(
                title = { SixflagsText.S5(text = stringResource(id = R.string.PassBenefits_RemovePass_Dialog_Header)) },
                message = {
                    SixflagsText.Body(
                        textAlign = TextAlign.Center,
                        text = dialogState.message,
                    )
                },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(id = R.string.Action_OK),
                        onClick = {
                            if (state.shouldNavigateHomeScreen) {
                                navigateToHomeScreen()
                            } else {
                                navigateBack()
                            }
                        },
                    )
                },
                showCloseIcon = false,
            )
        }

        else -> {}
    }
}

@Suppress("LongMethod")
@Composable
private fun PassBenefitsScreenContent(
    state: PassBenefitsState,
    navigateToCouponList: (String, CouponTypeUiModel, String, Int) -> Unit,
    navigateToWebView: (String) -> Unit,
    addToWallet: () -> Unit,
    navigateBack: () -> Unit,
    isParkHome: Boolean,
    onRemovePass: () -> Unit,
    onParkSelected: (Int) -> Unit,
) {
    Screen(backgroundColor = ColorPrimary) {
        LazyColumn(
            contentPadding = PaddingValues(top = StatusBarHeight + SpacingNormal),
        ) {
            if (state.pass != null) {
                item {
                    MyPassCard(
                        pass = state.pass!!,
                        footerContent = {
                            VerticalSpacer(size = SpacingLarge)
                            GoogleWalletButton(modifier = Modifier.clickable(addToWallet))
                        },
                        onRemovePassClick = {
                            onRemovePass()
                        },
                    )
                }
                item {
                    BenefitsWidget(state, navigateToWebView)
                }
                item {
                    VerticalSpacer(size = OneDp)
                }
                if (state.couponsInProgress) {
                    item {
                        CouponCategoryWidget(
                            folioId = state.pass!!.folioId,
                            coupons = state.coupons.toImmutableList(),
                            inProgress = true,
                            onCouponCategoryClicked = navigateToCouponList,
                            mediaNumber = state.pass!!.mediaNumber,
                            listParks = state.listParks,
                            onParkSelected = onParkSelected,
                            parkSelected = state.parkSelected,
                            dropDownSelectedPark = state.dropDownParkSelected,
                        )
                    }
                } else {
                    if (state.coupons.isNotEmpty()) {
                        item {
                            CouponCategoryWidget(
                                folioId = state.pass!!.folioId,
                                coupons = state.coupons.toImmutableList(),
                                inProgress = false,
                                onCouponCategoryClicked = navigateToCouponList,
                                mediaNumber = state.pass!!.mediaNumber,
                                listParks = state.listParks,
                                onParkSelected = onParkSelected,
                                parkSelected = state.parkSelected,
                                dropDownSelectedPark = state.dropDownParkSelected,
                            )
                        }
                    }
                }
                item {
                    VerticalSpacer(size = OneDp)
                }
                item {
                    state.pass?.let {
                        RemovePass(
                            passName = it.passName,
                            onRemovePass = onRemovePass,
                        )
                    }
                }
                item {
                    VerticalSpacer(size = OneDp)
                }
                item {
                    VerticalSpacer(size = SpacingXXXXXXSmall)
                }
                if (!isParkHome) {
                    item { VerticalSpacer(size = NavigationBarHeight + SpacingNormal) }
                }
            }
        }
        RoundedIconButton(
            modifier =
            Modifier
                .align(TopEnd)
                .padding(top = StatusBarHeight + SpacingMedium + SpacingXXXXLarge, end = SpacingLarge),
            backgroundColor = Black.copy(alpha = ALPHA_50),
            iconRes = R.drawable.ic_close,
            onClick = navigateBack,
        )
    }
}

@Composable
private fun RemovePass(
    passName: String,
    onRemovePass: () -> Unit,
) {
    ContentWidget(
        roundedBottomCorners = true,
        roundedTopCorners = true,
    ) { contentPadding ->
        Row(
            modifier =
            Modifier
                .padding(contentPadding)
                .clickable {
                    onRemovePass()
                },
            verticalAlignment = CenterVertically,
        ) {
            Icon(
                modifier = Modifier.padding(start = SpacingNormal),
                painter = painterResource(id = com.sixflags.android.core.ui.R.drawable.ic_trash),
                contentDescription = null,
                tint = TertiaryDarkest,
            )
            SixflagsText.BodySemiBold(
                modifier = Modifier.padding(end = SpacingNormal),
                text = stringResource(id = R.string.PassBenefits_RemovePass, passName),
                textColor = TertiaryDarkest,
                textSize = Dimens.TextSizeMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun BenefitsWidget(
    state: PassBenefitsState,
    navigateToWebView: (String) -> Unit,
) {
    ContentWidget(
        roundedTopCorners = true,
        roundedBottomCorners = true,
    ) {
        if (state.activeBenefits.isNotEmpty()) {
            val benefitTitle = if (state.pass?.hasBenefitsToShow == true) {
                stringResource(
                    id = R.string.MyPasses_PassContent_Action,
                ).uppercase()
            } else {
                stringResource(
                    id = R.string.PassBenefits_Content_BenefitsTitle,
                    state.pass?.passName.orEmpty(),
                ).uppercase()
            }
            SectionHeader(
                text = benefitTitle,
            )
            state.activeBenefits.forEach { benefit ->
                SimpleRowItemCard(
                    modifier =
                    Modifier
                        .height(PassBenefitItemHeight)
                        .padding(horizontal = SpacingLarge),
                    titleText = benefit.title,
                    descriptionText = benefit.caption ?: "",
                    descriptionTwoText = "",
                    descriptionTextColor = TertiaryDarkGreen,
                    backgroundColor = ColorButtonSecondary,
                    startContent = {
                        PassBenefitIcon(benefit = benefit)
                    },
                    isRedeemable = false,
                    redeemableText = "",
                )
                VerticalSpacer(size = SpacingXXXSmall)
            }
        }

        if (state.inactiveBenefits.isNotEmpty()) {
            SectionHeader(text = stringResource(id = R.string.PassBenefits_Content_UpgradeTitle))
            state.inactiveBenefits.forEach { benefit ->
                SimpleRowItemCard(
                    modifier =
                    Modifier
                        .height(PassBenefitItemHeight)
                        .padding(horizontal = SpacingLarge),
                    titleText = benefit.title,
                    descriptionText = benefit.caption ?: "",
                    descriptionTwoText = "",
                    backgroundColor = White,
                    endContent = {
                        Box(
                            modifier = Modifier.padding(SpacingXXXSmall),
                        ) {
                            SixflagsButton.Primary(
                                text = stringResource(id = R.string.PassBenefits_Content_Upgrade_Button),
                                onClick = { benefit.url?.let { navigateToWebView(it) } },
                                modifier = Modifier.wrapContentWidth(),
                            )
                        }
                    },
                    startContent = {
                        PassBenefitIcon(benefit = benefit)
                    },
                    onClick = { benefit.url?.let { navigateToWebView(it) } },
                    isRedeemable = false,
                    redeemableText = "",
                )
                VerticalSpacer(size = SpacingXXXSmall)
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    SixflagsText.H5(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(vertical = SpacingLarge),
        text = text.uppercase(),
        letterSpacing = LetterSpacingTwentyPercent,
        textAlign = TextAlign.Center,
        textSize = TextSizeH6,
    )
}

@Composable
private fun PassBenefitIcon(benefit: PassBenefitListItem) {
    Image(
        painter = painterResource(id = benefit.icon.toDrawableRes()),
        contentDescription = null,
    )
}

@Composable
private fun CouponCategoryWidget(
    folioId: String,
    mediaNumber: String,
    coupons: ImmutableList<CouponCategoryUiModel>,
    inProgress: Boolean,
    onCouponCategoryClicked: (String, CouponTypeUiModel, String, Int) -> Unit,
    listParks: List<DropDownUiModel>,
    onParkSelected: (Int) -> Unit,
    parkSelected: DropDownUiModel,
    dropDownSelectedPark: Int,
) {
    ContentWidget(
        modifier = Modifier.animateContentSize(),
        roundedBottomCorners = true,
        roundedTopCorners = true,
        titleText = stringResource(id = R.string.PassBenefits_Offers_Title),
    ) { contentPadding ->
        VerticalSpacer(size = contentPadding.calculateTopPadding())
        if (inProgress) {
            CircularProgressIndicator(
                modifier = Modifier.align(CenterHorizontally),
            )
        }
        if (!inProgress && coupons.isEmpty()) {
            SixflagsText.Body(
                modifier = Modifier.padding(SpacingLarge),
                text = stringResource(id = R.string.PassBenefits_EmptyContent_SpecialOffers),
                textAlign = TextAlign.Center,
                textColor = LightGray,
                letterSpacing = LetterSpacingSmall,
            )
        }
        if (!inProgress && coupons.isNotEmpty()) {
            GeneralStatusContainer(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                title = R.string.Coupons_Explanation_Banner_Header,
                text = R.string.Coupons_Explanation_Banner_Content,
                onClick = {},
            )
            VerticalSpacer(size = SpacingNormal)
            DropDownSelect(
                listElements = listParks,
                selectedItem = parkSelected,
                onClickItem = onParkSelected,
            )
        }

        VerticalSpacer(size = SpacingNormal)
        coupons.forEach { coupon ->
            SimpleRowItemCard(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                titleText = coupon.title,
                descriptionText = coupon.caption,
                descriptionTwoText = "",
                onClick = {
                    onCouponCategoryClicked(
                        folioId,
                        coupon.type,
                        mediaNumber,
                        dropDownSelectedPark,
                    )
                },
                startContent = {
                    CouponIcon(
                        color = coupon.type.asColor(),
                        icon = coupon.type.toDrawableRes(),
                    )
                },
                endContent = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_carret_right),
                        contentDescription = null,
                        tint = PrimaryNavyBlue,
                    )
                },
                isRedeemable = false,
                redeemableText = "",
            )
            VerticalSpacer(size = SpacingXXXSmall)
        }
    }
}

@Composable
private fun CouponIcon(
    color: Color,
    @DrawableRes icon: Int,
) {
    CircularBox(
        modifier = Modifier.size(Dimens.CouponIconSize),
        backgroundColor = color,
    ) {
        Image(
            modifier = Modifier.align(Center),
            painter = painterResource(id = icon),
            contentDescription = null,
        )
    }
}

@Composable
private fun TermsButtonWidget(onClick: () -> Unit) {
    ContentWidget(
        roundedTopCorners = true,
        roundedBottomCorners = true,
    ) { contentPadding ->
        Box(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(contentPadding),
        ) {
            SixflagsButton.Secondary(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingLarge),
                text = stringResource(id = R.string.PassBenefits_Action_Terms),
                onClick = onClick,
            )
        }
    }
}

@Preview
@Composable
private fun RemovePass_Preview() {
    RemovePass(passName = "Diamond All Parks Membership") {}
}

@DrawableRes
private fun PassBenefitIcon?.toDrawableRes(): Int {
    return when (this) {
        FLASH_PASS -> R.drawable.ic_flash_pass_benefit
        DINING_PASS -> R.drawable.ic_dining_plan_benefit
        FRIGHT_FEST -> R.drawable.ic_fright_fest_benefits
        PARKING -> R.drawable.ic_parking_benefit
        GO_KARTS -> R.drawable.ic_go_karts
        ATTRACTIONS -> R.drawable.ic_attraction_pass
        DISCOUNTED_FRIEND -> R.drawable.ic_discounted_bring_a_friend
        GATE_ADMISSION -> R.drawable.ic_gate_admission
        ALL_PARK_PASSPORT -> R.drawable.ic_stamp_all_park_passport
        else -> R.drawable.ic_ticket
    }
}
