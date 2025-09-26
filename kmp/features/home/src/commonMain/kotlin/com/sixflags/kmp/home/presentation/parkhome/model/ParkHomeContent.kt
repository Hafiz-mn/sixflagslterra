package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.home.presentation.model.HomeContent
import com.sixflags.kmp.home.presentation.model.PASS_UPGRADE_URL

/**
 * @param isStartBlock true if the top of this UI component should have rounded corners. Indicating
 *                     the start of a collection of blocks
 * @param isEndBlock true if the bottom of this UI component should have rounded corners. Indicating
 *                    the end of a collection of blocks
 */
@ImmutableModel
sealed class ParkHomeContent(
    open val id: String,
    open val isStartBlock: Boolean,
    open val isEndBlock: Boolean,
) {

    /** Represents Large UI Component for tickets/passes */
    @ImmutableModel
    data class TicketPassComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.TicketPass

    /** Represents a Park's Map (PDF or Interactive) */
    @ImmutableModel
    data class MapComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val map: MapUiModel,
        val bannerText: String,
        val showMapBanner: Boolean,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    /** Represents Gaming Reservations Banner*/
    @ImmutableModel
    data class GamingReservationComponent(
        val inProgress: Boolean,
        val errorMessage: String?,
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val gamingReservationList: List<GamingReservationUiModel>,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    /** Represents Button for My Passes section */
    @ImmutableModel
    data class MyPassesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val passCount: Int,
        override val upgradePassUrl: String = PASS_UPGRADE_URL.sanitiseUrl(),
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.MyPasses

    /** Represents Button for My Pictures section */
    @ImmutableModel
    data class MyPicturesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val pomVomUrl: String,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.MyPictures

    @ImmutableModel
    data class PromotionComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val textHeading: String,
        override val textSubheading1: String,
        override val textSubheading2: String,
        override val textButton: String,
        override val textRibbon: String,
        override val urlButton: String,
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val isPromotionBannerActive: Boolean = false,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.PromotionBanner

    @ImmutableModel
    data class MobileFoodOrderingComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val title: String,
        override val caption: String,
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.MobileFoodOrdering

    @ImmutableModel
    data class BlackFridaySalesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val headerText: String,
        override val descriptionText: String,
        override val secondDescriptionText: String,
        override val buttonText: String,
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.BlackFridaySales

    /** Represents a Row of Add On UI components, such as flash pass / parking etc... */
    @ImmutableModel
    data class AddOnsRowComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val inProgress: Boolean,
        override val errorMessage: String?,
        override val title: String,
        override val caption: String,
        override val showSeeAllCta: Boolean,
        override val addOns: List<AddOnUiModel>,
        override val storeUrl: String,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.AddOnsRow

    /**
     * Represents a Row of scrollable special events in the park
     *
     * @param inProgress true if the content is loading
     * @param errorMessage null if no error. If not null the content has failed to load, and message should be displayed
     */
    @ImmutableModel
    data class EventsComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val inProgress: Boolean,
        override val errorMessage: String?,
        override val title: String,
        override val subtitle: String,
        override val showSeeAllCta: Boolean,
        override val events: List<EventUiModel>,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.EventsRow

    /**
     * Represents a Row of scrollable rides in the park
     *
     * @param inProgress true if the content is loading
     * @param errorMessage null if no error. If not null the content has failed to load, and message should be displayed
     */
    @ImmutableModel
    data class RidesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val inProgress: Boolean,
        val errorMessage: String?,
        val title: String,
        val caption: String,
        val showSeeAllCta: Boolean,
        val rides: List<RideUiModel>,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    /**
     * Represents a Column of scrollable restaurants in the park
     *
     * @param inProgress true if the content is loading
     * @param errorMessage null if no error. If not null the content has failed to load, and message should be displayed
     */
    @ImmutableModel
    data class RestaurantsComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val inProgress: Boolean,
        val errorMessage: String?,
        val title: String,
        val subtitle: String,
        val restaurants: List<RestaurantUiModel>,
        val showSeeAllCta: Boolean,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    /** Represents footer content with accessibility and guide CTAs */
    @ImmutableModel
    data class ExploreParkComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val title: String,
        val subtitle: String,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    /** Represents a Roller Coaster graphic used to break up the content */
    @ImmutableModel
    data class CoasterComponent(
        override val id: String = UUID.randomUUIDAsString(),
    ) : ParkHomeContent(id, isStartBlock = false, isEndBlock = false), HomeContent.Coaster

    /** Represents footer content with accessibility and guide CTAs */
    @ImmutableModel
    data class FooterComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock), HomeContent.Footer

    @ImmutableModel
    data class ShopsComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val inProgress: Boolean,
        val errorMessage: String?,
        val title: String,
        val caption: String,
        val showSeeAllCta: Boolean,
        val shops: List<ShopUiModel>,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)

    @ImmutableModel
    data class ShowsComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val inProgress: Boolean,
        val errorMessage: String?,
        val title: String,
        val caption: String,
        val showSeeAllCta: Boolean,
        val shows: List<ShowUiModel>,
    ) : ParkHomeContent(id, isStartBlock, isEndBlock)
}
