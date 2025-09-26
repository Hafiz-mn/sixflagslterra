package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.PassesItemCard
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.kmp.core.ui.model.DeviceLanguageUIModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.DINING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.FLASH_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.PARKING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.POM_VOM_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.SPEEDY_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddOnsCarousel(
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    addOns: ImmutableList<AddOnUiModel>,
    titleText: String,
    captionText: String,
    onAddOnClick: (AddOnUiModel) -> Unit,
    onSpeedyClick: () -> Unit,
    onSeeAllClick: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        titleText = titleText,
        captionText = captionText,
        showSeeAll = true,
        onSeeAllClicked = onSeeAllClick,
    ) {
        CarouselWidget(
            pagerState = rememberPagerState { addOns.count() },
            pageCount = addOns.count(),
        ) { pageIndex ->
            val passItem = when (addOns[pageIndex].type) {
                POM_VOM_PASS -> PassesItemCard.POM_VOM_PASS
                FLASH_PASS -> PassesItemCard.FLASH_PASS
                PARKING_PASS -> PassesItemCard.PARKING_PASS
                DINING_PASS -> if (addOns[pageIndex].deviceLanguage == DeviceLanguageUIModel.FRENCH) {
                    PassesItemCard.DINING_PASS_FRENCH_IMAGE
                } else {
                    PassesItemCard.DINING_PASS
                }

                SPEEDY_PASS -> if (addOns[pageIndex].hasSpeedyMouseAccess) {
                    PassesItemCard.SPEEDY_PASS
                } else {
                    PassesItemCard.SPEEDY_PASS_NO_MOUSE
                }

                AddOnTypeUiModel.ALL_PARKS_PASS -> PassesItemCard.ALL_PARKS_PASS
            }
            AddOnCard(
                passItem = passItem,
                onClick = {
                    if (addOns[pageIndex].type == SPEEDY_PASS) {
                        onSpeedyClick()
                    } else {
                        onAddOnClick(addOns[pageIndex])
                    }
                },
            )
        }
    }
}

@Preview
@Composable
private fun AddOnsCarousel_Preview() {
    AddOnsCarousel(
        isStartBlock = true,
        isEndBlock = true,
        addOns = ImmutableList(listOf(AddOnUiModel(type = FLASH_PASS, url = "", false))),
        titleText = "One-Day Add-Ons",
        captionText = "Enhance Your Experience",
        onAddOnClick = {},
        onSeeAllClick = {},
        onSpeedyClick = {},
    )
}
