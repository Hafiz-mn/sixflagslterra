package com.sixflags.kmp.home.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel

/**
 * Binds components from AwayFromPark and ParkHome features that have shared/common components
 * to an agreed contract.
 */
sealed interface HomeContent {

    interface TicketPass : HomeContent {
        val id: String
    }

    @ImmutableModel
    interface EventsRow : HomeContent {
        val id: String
        val inProgress: Boolean
        val errorMessage: String?
        val title: String
        val subtitle: String
        val showSeeAllCta: Boolean
        val events: List<EventUiModel>
    }

    interface MyPasses : HomeContent {
        val id: String
        val passCount: Int
        val upgradePassUrl: String
    }

    interface MyPictures : HomeContent {
        val id: String
        val pomVomUrl: String
    }

    interface BlackFridaySales : HomeContent {
        val headerText: String
        val descriptionText: String
        val secondDescriptionText: String
        val buttonText: String
        val id: String
    }

    interface MobileFoodOrdering : HomeContent {
        val title: String
        val caption: String
        val id: String
    }

    interface PromotionBanner : HomeContent {
        val textHeading: String
        val textSubheading1: String
        val textSubheading2: String
        val textButton: String
        val textRibbon: String
        val urlButton: String
        val isPromotionBannerActive: Boolean
    }

    interface AddOnsRow : HomeContent {
        val id: String
        val inProgress: Boolean
        val errorMessage: String?
        val title: String
        val caption: String
        val showSeeAllCta: Boolean
        val addOns: List<AddOnUiModel>
        val storeUrl: String
    }

    interface Coaster : HomeContent {
        val id: String
    }

    interface Footer : HomeContent {
        val id: String
    }
}

internal const val MAX_CAROUSEL_ITEMS = 5
internal const val PASS_UPGRADE_URL = "https://mypass.sixflags.com"
