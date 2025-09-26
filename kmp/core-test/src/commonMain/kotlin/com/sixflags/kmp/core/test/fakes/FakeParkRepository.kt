package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.park.model.ParkDayHours
import com.sixflags.kmp.core.domain.park.model.ParkMap.Image
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.domain.park.model.ParkMap.Pdf
import com.sixflags.kmp.core.domain.park.model.PromotionBanner
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository
import com.sixflags.kmp.core.utils.LocationHandler
import com.soywiz.klock.DateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

@Suppress("ktlint:standard:max-line-length")
class FakeParkRepository(
    override val isError: Boolean,
    private val locationHandler: LocationHandler,
) : ParkRepository, FakeRepository {

    private val selectedPark = MutableStateFlow<Park?>(null)

    override fun getSelectedPark(): RepositoryResult<Park> {
        return repositoryResult { selectedPark.value!! }
    }

    override suspend fun setSelectedPark(parkId: Int) {
        selectedPark.emit(fakeParks.first { it.id == parkId })
    }

    override suspend fun clearSelectedPark() {
        selectedPark.emit(null)
    }

    override fun observeParks(
        skipMemoryCache: Boolean,
        skipDbCache: Boolean,
        refreshData: Boolean,
    ): Flow<RepositoryResult<List<Park>>> {
        return flowResult { repositoryResult { fakeParks } }
    }

    override fun refreshParks() {
        // Intentionally left blank
    }

    override fun observeSelectedPark(): Flow<Park?> = selectedPark

    override suspend fun getParkById(id: Int): RepositoryResult<Park> {
        return repositoryResult { fakeParks.first { it.id == id } }
    }

    override suspend fun observeParksByLocation(
        skipMemoryCache: Boolean,
        skipDbCache: Boolean,
        refreshData: Boolean,
        radius: Double,
        maxLimit: Int,
    ): Flow<RepositoryResult<List<Park>>> {
        return flowResult {
            if (locationHandler.hasLocationPermission()) {
                val userLocation = locationHandler.getLastKnownLocation()
                repositoryResult {
                    val parkList = mutableListOf<Park>()
                    val parkMap = fakeParks.groupBy { park ->
                        locationHandler.getDistanceBetween(park.location, userLocation)
                    }.filter { (distance, _) -> distance <= radius || radius == 0.0 }
                    parkMap.keys.sortedBy { distance -> distance }
                        .forEach { distance -> parkList.addAll(parkMap[distance] ?: emptyList()) }
                    parkList.take(if (maxLimit > 0) maxLimit else parkList.size)
                }
            } else {
                repositoryResult { fakeParks.take(if (maxLimit > 0) maxLimit else fakeParks.size) }
            }
        }
    }

    override suspend fun getFeaturedParks(): RepositoryResult<List<Park>> {
        return repositoryResult { fakeParks.filter { it.id in featuredParkIds } }
    }

    override suspend fun getParksByIds(ids: List<Int>): RepositoryResult<List<Park>> {
        return repositoryResult { fakeParks.filter { it.id in ids } }
    }

    companion object {
        const val INTERACTIVE_MAP_PARK_ID = 1
        const val NONE_INTERACTIVE_MAP_PARK_ID = 2

        val fakeParks = listOf(
            Park(
                id = 1,
                name = "Six Flags Over Texas",
                abbreviation = "SFOT",
                location = Location(32.754985, -97.070369),
                city = "Arlington",
                state = "Texas",
                stateAbv = "TX",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime(2023, 1, 6, 10, 0, 0),
                    DateTime(2023, 1, 6, 19, 0, 0),
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Interactive(
                    mapId = 2048,
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = null,
                healthSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/safety-protocols",
                guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                parkPoliciesUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/park-policies",
                accessibilityFaqUrl = "",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/overtexas/group-sales#open-modal",
                bookFlashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                chatUrl = "",
                speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                hasSpeedyLogoAccess = true,
                promotionBanner = PromotionBanner(
                    textRibbon = "",
                    textSubheading2 = "",
                    textSubheading1 = "",
                    urlButton = "",
                    textHeading = "",
                    startTime = DateTime.now(),
                    endTime = DateTime.now(),
                    textButton = "",
                    isPromotionBannerActive = false,
                ),
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
            Park(
                id = 2,
                name = "Six Flags Over Georgia",
                abbreviation = "SFOG",
                location = Location(33.7684, -84.5479),
                city = "Austell",
                state = "Georgia",
                stateAbv = "GA",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime.now().dateDayStart,
                    DateTime.now().dateDayEnd,
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Pdf(
                    pdfUrl = "https://static.sixflags.com/app/maps/Spring2018/pdf-maps/hhtx_park-map-compressed.pdf",
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/accessibility",
                healthSafetyUrl = null,
                guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                parkPoliciesUrl = "",
                accessibilityFaqUrl = "https://www.sixflags.com/overgeorgia/help/frequently-asked-questions",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/overgeorgia/group-sales#open-modal",
                bookFlashPassUrl = null,
                chatUrl = "",
                speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                hasSpeedyLogoAccess = true,
                promotionBanner = PromotionBanner(
                    textRibbon = "",
                    textSubheading2 = "",
                    textSubheading1 = "",
                    urlButton = "",
                    textHeading = "",
                    startTime = DateTime.now(),
                    endTime = DateTime.now(),
                    textButton = "",
                    isPromotionBannerActive = false,
                ),
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
            Park(
                id = 3,
                name = "Six Flags St. Louis",
                abbreviation = "SFSL",
                location = Location(38.515001, -90.675783),
                city = "Eureka",
                state = "Missouri",
                stateAbv = "MO",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime.now().dateDayStart,
                    DateTime.now().dateDayEnd,
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Image(
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "https://www.sixflags.com/stlouis/group-sales#open-modal",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = "https://www.sixflags.com/stlouis/plan-your-visit/accessibility",
                healthSafetyUrl = "https://www.sixflags.com/stlouis/plan-your-visit/guest-safety",
                guestSafetyUrl = null,
                parkPoliciesUrl = "https://www.sixflags.com/stlouis/plan-your-visit/park-policies",
                accessibilityFaqUrl = "https://www.sixflags.com/stlouis/help/frequently-asked-questions",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/stlouis/group-sales#open-modal",
                bookFlashPassUrl = "https://www.sixflags.com/stlouis/group-sales#open-modal",
                chatUrl = "",
                speedySeasonStoreUrl = "",
                speedyDailyStoreUrl = null,
                hasSpeedyLogoAccess = false,
                promotionBanner = PromotionBanner(
                    textRibbon = "",
                    textSubheading2 = "",
                    textSubheading1 = "",
                    urlButton = "",
                    textHeading = "",
                    startTime = DateTime.now(),
                    endTime = DateTime.now(),
                    textButton = "",
                    isPromotionBannerActive = false,
                ),
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
            Park(
                id = 4,
                name = "Six Flags Over Texas",
                abbreviation = "SFOT",
                location = Location(32.754985, -97.070369),
                city = "Arlington",
                state = "Texas",
                stateAbv = "TX",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime(2023, 1, 6, 10, 0, 0),
                    DateTime(2023, 1, 6, 19, 0, 0),
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Interactive(
                    mapId = 2048,
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = null,
                healthSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/safety-protocols",
                guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                parkPoliciesUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/park-policies",
                accessibilityFaqUrl = "",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/overtexas/group-sales#open-modal",
                bookFlashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                chatUrl = "",
                speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                hasSpeedyLogoAccess = true,
                promotionBanner = PromotionBanner(
                    textRibbon = "",
                    textSubheading2 = "",
                    textSubheading1 = "",
                    urlButton = "",
                    textHeading = "",
                    startTime = DateTime.now(),
                    endTime = DateTime.now(),
                    textButton = "",
                    isPromotionBannerActive = false,
                ),
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
            Park(
                id = 6,
                name = "Six Flags Magic Mountain",
                abbreviation = "SFMM",
                location = Location(33.7684, -84.5479),
                city = "Austell",
                state = "Georgia",
                stateAbv = "GA",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime.now().dateDayStart,
                    DateTime.now().dateDayEnd,
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Pdf(
                    pdfUrl = "https://static.sixflags.com/app/maps/Spring2018/pdf-maps/hhtx_park-map-compressed.pdf",
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = "https://www.sixflags.com/stlouis/plan-your-visit/accessibility",
                healthSafetyUrl = "https://www.sixflags.com/stlouis/plan-your-visit/guest-safety",
                guestSafetyUrl = "https://www.sixflags.com/magicmountain/plan-your-visit/guest-safety",
                parkPoliciesUrl = null,
                accessibilityFaqUrl = "",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/magicmountain/group-sales#open-modal",
                bookFlashPassUrl = null,
                chatUrl = "",
                speedySeasonStoreUrl = null,
                speedyDailyStoreUrl = null,
                hasSpeedyLogoAccess = false,
                promotionBanner = PromotionBanner(
                    textRibbon = "",
                    textSubheading2 = "",
                    textSubheading1 = "",
                    urlButton = "",
                    textHeading = "",
                    startTime = DateTime.now(),
                    endTime = DateTime.now(),
                    textButton = "",
                    isPromotionBannerActive = false,
                ),
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
            Park(
                id = 8,
                name = "Six Flags Over Texas",
                abbreviation = "SFOT",
                location = Location(32.754985, -97.070369),
                city = "Arlington",
                state = "Texas",
                stateAbv = "TX",
                thumbnailUrl = "",
                parkImageUrl = "",
                openingHours = ParkDayHours(
                    DateTime(2023, 1, 6, 10, 0, 0),
                    DateTime(2023, 1, 6, 19, 0, 0),
                    "America/Chicago",
                ),
                isWaterPark = false,
                parkMap = Interactive(
                    mapId = 2048,
                    imageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                ),
                parkingPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                flashPassPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                diningPurchaseUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                accessibilityGuideUrl = null,
                healthSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/safety-protocols",
                guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                parkPoliciesUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/park-policies",
                accessibilityFaqUrl = "",
                groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                groupPassInquiryUrl = "https://www.sixflags.com/overtexas/group-sales#open-modal",
                bookFlashPassUrl = null,
                chatUrl = "",
                speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                hasSpeedyLogoAccess = true,
                promotionBanner = null,
                parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/styles/app_map_image_1440/public/img-homescreen-ff-sfot-1440_0.jpg",
                pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
            ),
        )

        val featuredParkIds = listOf(1)
    }
}
