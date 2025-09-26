package com.sixflags.kmp.core.domain.park

import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.api.data.api.park.model.ParkApiModel
import com.sixflags.kmp.core.api.data.api.park.model.ParkHoursApiModel
import com.sixflags.kmp.core.api.data.api.park.model.ParksApiModel
import com.sixflags.kmp.core.api.data.api.park.model.PromotionBannerApiModel
import com.sixflags.kmp.core.data.americaStatesMap
import com.sixflags.kmp.core.db.ParkDbModel
import com.sixflags.kmp.core.db.dao.model.ParkHoursDbModel
import com.sixflags.kmp.core.db.dao.model.PromotionBannerDbModel
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.park.model.ParkDayHours
import com.sixflags.kmp.core.domain.park.model.ParkMap
import com.sixflags.kmp.core.domain.park.model.ParkMap.Image
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.domain.park.model.ParkMap.Pdf
import com.sixflags.kmp.core.domain.park.model.PromotionBanner
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.mapDateTimeStringWithOffset
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.core.utils.parseDateTimeNullable
import com.soywiz.klock.Date
import com.soywiz.klock.DateTime

class ParkRepositoryMapper(
    private val dateTimeProvider: DateTimeProvider,
) {

    fun mapParks(apiModel: ParksApiModel): List<Park> {
        return apiModel.parks.map(::mapPark)
    }

    fun mapParks(dbModels: List<ParkDbModel>): List<Park> {
        return dbModels.map(::mapParkDbModel)
    }

    private fun mapParkDbModel(dbModel: ParkDbModel): Park {
        return Park(
            id = dbModel.id.toInt(),
            name = dbModel.name,
            abbreviation = dbModel.abbreviation,
            city = dbModel.city,
            state = americaStatesMap[dbModel.state]!!,
            stateAbv = dbModel.state,
            thumbnailUrl = dbModel.thumbnailUrl,
            parkImageUrl = dbModel.parkImageUrl,
            location = Location(dbModel.latitude, dbModel.longitude),
            openingHours = mapParkHoursDbModel(dbModel.hours.orEmpty()),
            isWaterPark = dbModel.isWaterPark,
            parkMap = mapParkMap(dbModel.concept3dMapId, dbModel.pdfMapUrl, dbModel.mapImageUrl),
            parkingPurchaseUrl = dbModel.parkingUrl,
            storeUrl = dbModel.storeUrl,
            flashPassPurchaseUrl = dbModel.flashPassUrl,
            diningPurchaseUrl = dbModel.diningUrl,
            accessibilityGuideUrl = dbModel.accessibilityGuideUrl,
            healthSafetyUrl = dbModel.healthSafetyUrl,
            guestSafetyUrl = dbModel.guestSafetyUrl,
            parkPoliciesUrl = dbModel.parkPoliciesUrl,
            accessibilityFaqUrl = dbModel.accessibilityFaqUrl,
            groupPassPurchaseUrl = dbModel.groupPassPurchaseUrl,
            groupPassInquiryUrl = dbModel.groupPassInquiryUrl,
            bookFlashPassUrl = dbModel.bookFlashPassUrl,
            chatUrl = dbModel.chatUrl,
            hasSpeedyLogoAccess = dbModel.hasSpeedyLogoAccess,
            speedyDailyStoreUrl = dbModel.speedyDailyStoreUrl,
            speedySeasonStoreUrl = dbModel.speedySeasonStoreUrl,
            promotionBanner = dbModel.promotionBanner?.let { mapPromotionBannerDbModel(it) },
            parkMapPreviewImageUrl = dbModel.parkMapPreviewImageUrl.orEmpty(),
            pictureStoreUrl = dbModel.pictureStoreUrl.orEmpty(),
            pomVomUrl = dbModel.pomVomUrl.orEmpty(),
            allParkPassportStoreUrl = dbModel.allParkPassportStoreUrl.orEmpty(),
        )
    }

    fun mapPark(park: ParkApiModel): Park {
        return Park(
            id = park.id,
            name = park.name,
            abbreviation = park.getAbbreviation(),
            location = Location(park.location.latitude, park.location.longitude),
            city = park.city,
            state = americaStatesMap[park.state].orEmpty(),
            stateAbv = park.state,
            thumbnailUrl = park.parkImages.thumbnailUrl!!,
            parkImageUrl = park.parkImages.imageUrl!!, // Assuming parks images for a Park will always exist
            openingHours = mapParkHours(park.hours.orEmpty()),
            isWaterPark = park.isWaterPark,
            parkMap = mapParkMap(park.concept3dMapId, park.pdfUrl, park.mapImages.imageUrl),
            parkingPurchaseUrl = park.parkingUrl.orEmpty(),
            storeUrl = park.storeUrl.orEmpty(),
            flashPassPurchaseUrl = park.flashPassUrl,
            diningPurchaseUrl = park.diningUrl.orEmpty(),
            accessibilityGuideUrl = park.accessibilityGuideUrl?.sanitiseUrl(),
            healthSafetyUrl = park.healthSafetyUrl?.sanitiseUrl(),
            guestSafetyUrl = park.guestSafetyUrl?.sanitiseUrl(),
            parkPoliciesUrl = park.parkPoliciesUrl?.sanitiseUrl(),
            accessibilityFaqUrl = park.accessibilityFaqUrl?.sanitiseUrl(),
            groupPassPurchaseUrl = park.groupPassPurchaseUrl.orEmpty(),
            groupPassInquiryUrl = park.groupPassInquiryUrl?.sanitiseUrl().orEmpty(),
            bookFlashPassUrl = park.bookFlashPassUrl,
            chatUrl = park.chatUrl.orEmpty(),
            hasSpeedyLogoAccess = park.hasSpeedyLogoAccess(),
            speedyDailyStoreUrl = park.speedyDailyStoreUrl.orEmpty(),
            speedySeasonStoreUrl = park.speedySeasonStoreUrl.orEmpty(),
            promotionBanner = park.promotionBanner?.let { mapPromotionBannerModel(it) },
            parkMapPreviewImageUrl = park.parkMapPreviewImageUrl.orEmpty(),
            pictureStoreUrl = park.pictureStoreUrl.orEmpty(),
            pomVomUrl = park.pomVomUrl.orEmpty(),
            allParkPassportStoreUrl = park.allParkPassportStoreUrl.orEmpty(),
        )
    }

    private fun mapParkMap(
        concept3dMapId: String?,
        pdfUrl: String?,
        mapImageUrl: String?,
    ): ParkMap {
        return when {
            concept3dMapId != null -> Interactive(
                mapId = concept3dMapId.toInt(),
                imageUrl = mapImageUrl.orEmpty(),
            )

            pdfUrl != null -> Pdf(
                pdfUrl = pdfUrl,
                imageUrl = mapImageUrl.orEmpty(),
            )

            else -> Image(
                imageUrl = mapImageUrl.orEmpty(),
            )
        }
    }

    private fun mapParkHours(hours: List<ParkHoursApiModel>): ParkDayHours? {
        return hours.getHoursForDay(dateTimeProvider.now().date)?.let { apiModel ->
            val openUtc = mapDateTimeToUtc(apiModel.openDateTime, apiModel.timezoneId)
            val closeUtc = mapDateTimeToUtc(apiModel.closeDateTime, apiModel.timezoneId)
            if (openUtc != null && closeUtc != null) {
                ParkDayHours(
                    openUtc = openUtc,
                    closeUtc = closeUtc,
                    timezoneId = apiModel.timezoneId,
                )
            } else {
                null
            }
        }
    }

    private fun mapPromotionBannerModel(promotionBannerModel: PromotionBannerApiModel): PromotionBanner {
        return PromotionBanner(
            textHeading = promotionBannerModel.textHeading,
            textSubheading1 = promotionBannerModel.textSubheading1,
            textSubheading2 = promotionBannerModel.textSubheading2,
            textButton = promotionBannerModel.textButton,
            urlButton = promotionBannerModel.urlButton,
            textRibbon = promotionBannerModel.textRibbon,
            startTime = promotionBannerModel.startTime.parseDateTime(),
            endTime = promotionBannerModel.endTime.parseDateTime(),
            isPromotionBannerActive = isPromotionBannerActive(
                promotionBannerModel.startTime.parseDateTime(),
                promotionBannerModel.endTime.parseDateTime(),
            ),
        )
    }

    private fun mapPromotionBannerDbModel(promotionBannerDbModel: PromotionBannerDbModel): PromotionBanner {
        return PromotionBanner(
            textHeading = promotionBannerDbModel.textHeading,
            textSubheading1 = promotionBannerDbModel.textSubheading1,
            textSubheading2 = promotionBannerDbModel.textSubheading2,
            textButton = promotionBannerDbModel.textButton,
            urlButton = promotionBannerDbModel.urlButton,
            textRibbon = promotionBannerDbModel.textRibbon,
            startTime = promotionBannerDbModel.startTime.parseDateTime(),
            endTime = promotionBannerDbModel.endTime.parseDateTime(),
            isPromotionBannerActive = isPromotionBannerActive(
                promotionBannerDbModel.startTime.parseDateTime(),
                promotionBannerDbModel.endTime.parseDateTime(),
            ),
        )
    }

    private fun mapParkHoursDbModel(hours: List<ParkHoursDbModel>): ParkDayHours? {
        return hours.firstOrNull {
            val dateTime = it.operatingDate.parseDateTimeNullable()
            if (dateTime != null) {
                dateTime.date == dateTimeProvider.now().date
            } else {
                false
            }
        }?.let { dbModel ->
            val openUtc = mapDateTimeToUtc(dbModel.openDateTime, dbModel.timezoneId)
            val closeUtc = mapDateTimeToUtc(dbModel.closeDateTime, dbModel.timezoneId)
            if (openUtc != null && closeUtc != null) {
                ParkDayHours(
                    openUtc = openUtc,
                    closeUtc = closeUtc,
                    timezoneId = dbModel.timezoneId,
                )
            } else {
                null
            }
        }
    }

    private fun mapDateTimeToUtc(dateTime: String, timezoneId: String): DateTime? {
        val dateTimeStringWithOffset = mapDateTimeStringWithOffset(dateTime, timezoneId)
        if (dateTimeStringWithOffset == null) {
            return null
        }
        try {
            val zonedDateTime = DateTime.fromString(dateTimeStringWithOffset)
            return zonedDateTime.utc
        } catch (e: Exception) {
            return null
        }
    }

    private fun isPromotionBannerActive(
        startDate: DateTime,
        endDate: DateTime,
    ): Boolean {
        val currentDay = dateTimeProvider.now()
        return currentDay in startDate..endDate
    }
}

private fun List<ParkHoursApiModel>.getHoursForDay(date: Date): ParkHoursApiModel? {
    return firstOrNull {
        val dateTime = it.operatingDate.parseDateTime()
        dateTime.date == date
    }
}
