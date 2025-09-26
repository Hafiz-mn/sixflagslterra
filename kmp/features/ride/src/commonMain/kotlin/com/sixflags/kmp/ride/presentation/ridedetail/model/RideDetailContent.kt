package com.sixflags.kmp.ride.presentation.ridedetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel

@ImmutableModel
sealed class RideDetailContent {

    @ImmutableModel
    data class InfoComponent(
        val coverImageUrl: String,
        val name: String,
        val rideType: String,
        val id: Int,
        val isFlashPassEligible: Boolean,
        val dailyFlashPassUrl: String?,
        val oneShotFlashPassUrl: String?,
        val waitTime: String?,
        val parkSection: String?,
        val location: LocationUiModel,
        val rideStatus: RideStatusUiModel,
        val sponsor: SponsorUiModel?,
        val isLive: Boolean,
    ) : RideDetailContent()

    @ImmutableModel
    data class StatsListComponent(
        val stats: List<RideStatValue>,
        val rideStatus: RideStatusUiModel,
    ) : RideDetailContent()

    @ImmutableModel
    data class StatsGridComponent(
        val span: Int,
        val stats: List<RideStatValue>,
        val rideStatus: RideStatusUiModel,
    ) : RideDetailContent()

    @ImmutableModel
    data class VideoComponent(
        val url: String,
    ) : RideDetailContent()

    @Deprecated("Remove Accessibility links from Ride detail screen")
    @ImmutableModel
    data class AccessibilityLinksComponent(
        val accessibilityGuideUrl: String,
        val healthAndSafetyUrl: String,
        val guestSafetyUrl: String,
        val parkPoliciesUrl: String,
        val faqUrl: String,
    ) : RideDetailContent()

    @ImmutableModel
    data class TextComponent(
        val body: String,
    ) : RideDetailContent()
}
