package com.sixflags.kmp.home.presentation.awayfrompark.model

import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.CoasterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.EventsComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.FooterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.ParksRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.SelectParkComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.model.HomeContent
import com.sixflags.kmp.home.presentation.model.PASS_UPGRADE_URL

/**
 * @param isStartBlock true if the top of this UI component should have rounded corners. Indicating
 *                     the start of a collection of blocks
 * @param isEndBlock true if the bottom of this UI component should have rounded corners. Indicating
 *                    the end of a collection of blocks
 */
@ImmutableModel
sealed class AwayFromParkContent(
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
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.TicketPass

    /** Represents large Button to select a park */
    @ImmutableModel
    data class SelectParkComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock)

    /**
     * Represents a Row of scrollable park content
     *
     * @param inProgress true if the content is loading
     * @param errorMessage null if no error. If not null the content has failed to load, and message should be displayed
     */
    @ImmutableModel
    data class ParksRowComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        val inProgress: Boolean,
        val errorMessage: String?,
        val title: String,
        val caption: String,
        val parks: List<ParkUiModel>,
        val showSeeAllCta: Boolean,
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock)

    /** Represents Button for My Passes section */
    @ImmutableModel
    data class MyPassesComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
        override val passCount: Int,
        override val upgradePassUrl: String = PASS_UPGRADE_URL.sanitiseUrl(),
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.MyPasses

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
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.AddOnsRow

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
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.EventsRow

    /** Represents a Roller Coaster graphic used to break up the content */
    @ImmutableModel
    data class CoasterComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.Coaster

    /** Represents footer content with accessibility and guide CTAs */
    @ImmutableModel
    data class FooterComponent(
        override val id: String = UUID.randomUUIDAsString(),
        override val isStartBlock: Boolean = false,
        override val isEndBlock: Boolean = false,
    ) : AwayFromParkContent(id, isStartBlock, isEndBlock), HomeContent.Footer
}

fun AwayFromParkContent.copy(
    isStartBlock: Boolean = this.isStartBlock,
    isEndBlock: Boolean = this.isEndBlock,
): AwayFromParkContent {
    return when (this) {
        is AddOnsRowComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is CoasterComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is EventsComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is FooterComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is MyPassesComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is ParksRowComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is SelectParkComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
        is TicketPassComponent -> copy(isStartBlock = isStartBlock, isEndBlock = isEndBlock)
    }
}
