package com.sixflags.kmp.core.domain.park.model

import com.sixflags.kmp.core.model.Location

/**
 * An important thing to note with the [Park] object is the understanding of the `id` of that park.
 * The backend has two separate IDs that uniquely identify parks - `parkId` and `drupalParkId`. These
 * two values can be different on any given park.
 *
 * For example:
 * Six Flags Over Texas parkId == 1 drupalParkId == 1
 * Six Flags Magic Mountain parkId == 5 drupalParkId == 6
 *
 * Whats important to understand here is that the backend _always_ sends the `drupalParkId` value
 * in the `id` field of every park. So while on the client we never actually use the reference
 * `drupalParkId`, we are _always_ using that value.
 */
data class Park(
    val id: Int,
    val name: String,
    val abbreviation: String,
    val city: String,
    val state: String,
    val stateAbv: String,
    val thumbnailUrl: String,
    val parkImageUrl: String,
    val location: Location,
    val openingHours: ParkDayHours?,
    val isWaterPark: Boolean,
    val parkMap: ParkMap,
    val storeUrl: String,
    val diningPurchaseUrl: String,
    val parkingPurchaseUrl: String,
    val flashPassPurchaseUrl: String?,
    val bookFlashPassUrl: String?,
    val accessibilityGuideUrl: String?,
    val healthSafetyUrl: String?,
    val guestSafetyUrl: String?,
    val parkPoliciesUrl: String?,
    val accessibilityFaqUrl: String?,
    val groupPassPurchaseUrl: String,
    val groupPassInquiryUrl: String,
    val chatUrl: String,
    val hasSpeedyLogoAccess: Boolean,
    val speedyDailyStoreUrl: String?,
    val speedySeasonStoreUrl: String?,
    val promotionBanner: PromotionBanner?,
    val parkMapPreviewImageUrl: String,
    val pictureStoreUrl: String?,
    val pomVomUrl: String?,
    val allParkPassportStoreUrl: String?,
) {
    fun hasInteractiveMap(): Boolean = parkMap is ParkMap.Interactive
}
