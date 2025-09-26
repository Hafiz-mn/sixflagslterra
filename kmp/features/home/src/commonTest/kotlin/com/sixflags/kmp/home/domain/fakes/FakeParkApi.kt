package com.sixflags.kmp.home.domain.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ImageApiModel
import com.sixflags.kmp.core.api.data.api.core.model.LocationApiModel
import com.sixflags.kmp.core.api.data.api.park.ParkApi
import com.sixflags.kmp.core.api.data.api.park.model.ParkApiModel
import com.sixflags.kmp.core.api.data.api.park.model.ParksApiModel
import com.sixflags.kmp.core.test.FakeApi

@Suppress("ktlint:standard:max-line-length")
internal class FakeParkApi(
    override val isError: Boolean,
) : ParkApi, FakeApi {

    override suspend fun getAllParks(): ApiResult<ParksApiModel> = apiResult { fakeParks }

    companion object {
        val fakeParks = ParksApiModel(
            parks = listOf(
                ParkApiModel(
                    id = 1,
                    name = "Six Flags Over Texas",
                    location = LocationApiModel(
                        latitude = 32.756835,
                        longitude = -97.069826,
                    ),
                    city = "Arlington",
                    state = "TX",
                    parkImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1080x530.jpg",
                    ),
                    mapImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1080x530.jpg",
                    ),
                    hours = emptyList(),
                    isWaterPark = false,
                    pdfUrl = "https://static.sixflags.com/app/maps/Spring2018/pdf-maps/hhtx_park-map-compressed.pdf",
                    concept3dMapId = "2048",
                    parkingUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                    storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    flashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                    diningUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                    accessibilityGuideUrl = null,
                    healthSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/safety-protocols",
                    guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                    parkPoliciesUrl = "",
                    accessibilityFaqUrl = "https://www.sixflags.com/overgeorgia/help/frequently-asked-questions",
                    groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                    groupPassInquiryUrl = "https://www.sixflags.com/overtexas/group-sales#open-modal",
                    bookFlashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                    chatUrl = "",
                    speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                    speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                    parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                    pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
                ),
                ParkApiModel(
                    id = 2,
                    name = "Six Flags Over Georgia",
                    location = LocationApiModel(
                        latitude = 33.768779,
                        longitude = -84.551239,
                    ),
                    city = "Austell",
                    state = "GA",
                    parkImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1080x530.jpg",
                    ),
                    mapImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1080x530.jpg",
                    ),
                    hours = emptyList(),
                    isWaterPark = false,
                    pdfUrl = "https://static.sixflags.com/app/maps/Spring2018/pdf-maps/hhtx_park-map-compressed.pdf",
                    concept3dMapId = null,
                    parkingUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                    storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    flashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                    diningUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                    accessibilityGuideUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/accessibility",
                    healthSafetyUrl = null,
                    guestSafetyUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/guest-safety",
                    parkPoliciesUrl = "https://www.sixflags.com/overgeorgia/plan-your-visit/park-policies",
                    accessibilityFaqUrl = "",
                    groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                    groupPassInquiryUrl = "https://www.sixflags.com/overgeorgia/group-sales#open-modal",
                    bookFlashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                    chatUrl = "",
                    speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                    speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                    parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                    pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
                ),
                ParkApiModel(
                    id = 3,
                    name = "Six Flags St. Louis",
                    location = LocationApiModel(
                        latitude = 38.515001,
                        longitude = -90.675783,
                    ),
                    city = "Eureka",
                    state = "MO",
                    parkImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFSL_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFSL_Blur_1080x530.jpg",
                    ),
                    mapImages = ImageApiModel(
                        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1080x530.jpg",
                    ),
                    hours = emptyList(),
                    isWaterPark = false,
                    pdfUrl = "https://static.sixflags.com/app/maps/Spring2018/pdf-maps/hhtx_park-map-compressed.pdf",
                    concept3dMapId = null,
                    parkingUrl = "https://www.sixflags.com/overtexas/?keyword=Parking",
                    storeUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    flashPassUrl = null,
                    diningUrl = "https://www.sixflags.com/overtexas/?keyword=ODDD",
                    accessibilityGuideUrl = "https://www.sixflags.com/stlouis/plan-your-visit/accessibility",
                    healthSafetyUrl = "https://www.sixflags.com/stlouis/plan-your-visit/guest-safety",
                    guestSafetyUrl = null,
                    parkPoliciesUrl = "https://www.sixflags.com/stlouis/plan-your-visit/park-policies",
                    accessibilityFaqUrl = "https://www.sixflags.com/stlouis/help/frequently-asked-questions",
                    groupPassPurchaseUrl = "https://sf-ar.store.sixflags.com/calendarPricingWithImage/CalendarGroups",
                    groupPassInquiryUrl = "https://www.sixflags.com/stlouis/group-sales#open-modal",
                    bookFlashPassUrl = "https://www.sixflags.com/overtexas/?keyword=Wizardflash",
                    chatUrl = "",
                    speedySeasonStoreUrl = "https://www.sixflags.com/overtexas/?keyword=passverification",
                    speedyDailyStoreUrl = "https://www.sixflags.com/overtexas/?keyword=parkingqr",
                    parkMapPreviewImageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOG_Blur_1440x707.jpg",
                    pictureStoreUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    pomVomUrl = "https://www.sixflags.com/overtexas/?keyword=Wizard",
                    allParkPassportStoreUrl = "https://www.sixflags.com/overtexas/?keyword=25L6APPUpgrade",
                ),
            ),
        )
    }
}
