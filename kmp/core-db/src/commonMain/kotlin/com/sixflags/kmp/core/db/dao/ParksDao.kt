package com.sixflags.kmp.core.db.dao

import com.sixflags.kmp.core.api.data.api.park.model.ParkApiModel
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.dao.model.ParkHoursDbModel
import com.sixflags.kmp.core.db.dao.model.PromotionBannerDbModel
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.withContext

class ParksDao constructor(
    private val dbRef: SixFlagsDb,
    private val dispatcherProvider: DispatcherProvider,
) {
    private val queries = dbRef.parkDbModelQueries

    suspend fun getAllParks() =
        withContext(dispatcherProvider.io()) {
            queries.getAllParks().executeAsList()
        }

    suspend fun insertUpdateParks(parks: List<ParkApiModel>) {
        withContext(dispatcherProvider.io()) {
            dbRef.transaction {
                parks.forEach { park ->
                    queries.insertReplacePark(
                        id = park.id.toLong(),
                        name = park.name,
                        abbreviation = park.getAbbreviation(),
                        city = park.city,
                        state = park.state,
                        parkImageUrl = park.parkImages.imageUrl.orEmpty(),
                        thumbnailUrl = park.parkImages.thumbnailUrl.orEmpty(),
                        latitude = park.location.latitude,
                        longitude = park.location.longitude,
                        concept3dMapId = park.concept3dMapId,
                        mapImageUrl = park.mapImages.imageUrl,
                        pdfMapUrl = park.pdfUrl,
                        isWaterPark = park.isWaterPark,
                        parkingUrl = park.parkingUrl.orEmpty(),
                        storeUrl = park.storeUrl.orEmpty(),
                        flashPassUrl = park.flashPassUrl,
                        diningUrl = park.diningUrl.orEmpty(),
                        accessibilityGuideUrl = park.accessibilityGuideUrl,
                        healthSafetyUrl = park.healthSafetyUrl,
                        guestSafetyUrl = park.guestSafetyUrl,
                        parkPoliciesUrl = park.parkPoliciesUrl,
                        accessibilityFaqUrl = park.accessibilityFaqUrl,
                        hours =
                        park.hours?.map {
                            ParkHoursDbModel(
                                openDateTime = it.openDateTime,
                                closeDateTime = it.closeDateTime,
                                operatingDate = it.operatingDate,
                                timezoneId = it.timezoneId,
                            )
                        },
                        groupPassPurchaseUrl = park.groupPassPurchaseUrl.orEmpty(),
                        groupPassInquiryUrl = park.groupPassInquiryUrl.orEmpty(),
                        bookFlashPassUrl = park.bookFlashPassUrl,
                        chatUrl = park.chatUrl.orEmpty(),
                        speedyDailyStoreUrl = park.speedyDailyStoreUrl.orEmpty(),
                        speedySeasonStoreUrl = park.speedySeasonStoreUrl.orEmpty(),
                        hasSpeedyLogoAccess = park.hasSpeedyLogoAccess(),
                        promotionBanner =
                        park.promotionBanner?.let {
                            PromotionBannerDbModel(
                                textHeading = it.textHeading,
                                textButton = it.textButton,
                                textSubheading1 = it.textSubheading1,
                                textSubheading2 = it.textSubheading2,
                                textRibbon = it.textRibbon,
                                urlButton = it.urlButton,
                                endTime = it.endTime,
                                startTime = it.startTime,
                            )
                        },
                        parkMapPreviewImageUrl = park.parkMapPreviewImageUrl,
                        pictureStoreUrl = park.pictureStoreUrl,
                        pomVomUrl = park.pomVomUrl,
                        allParkPassportStoreUrl = park.allParkPassportStoreUrl,
                    )
                }
            }
        }
    }
}
