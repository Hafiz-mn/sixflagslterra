package com.sixflags.kmp.ride.domain

import com.sixflags.kmp.core.api.data.api.core.model.SponsorApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideAttributesApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RidePreviewApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideStatusApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideThrillLevelApiModel
import com.sixflags.kmp.core.api.data.api.ride.model.RideTypeApiModel
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RideAttributes
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.ride.model.RideStatus
import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.model.Location

internal class RideRepositoryMapper {

    fun mapRides(rides: List<RidePreviewApiModel>): List<RidePreview> {
        return rides.map(::mapRide)
    }

    fun mapRide(ride: RidePreviewApiModel): RidePreview {
        // Business rule:
        // We consider only the first ride type from the
        // list of ride types that the API returns
        val type = mapRideType(ride.rideType?.firstOrNull())

        return RidePreview(
            id = ride.id,
            type = type,
            isFeatured = ride.isFeatured,
            isFlashPassEligible = ride.isFlashPassEligible,
            name = ride.name,
            imageUrl = ride.landscapeImageUrl ?: ride.thumbnailUrl.orEmpty(),
            thumbnailUrl = ride.squareImageUrl ?: ride.thumbnailUrl.orEmpty(),
            waitTime = ride.waitTime,
            status = mapRideStatus(ride.status),
            location = Location(
                latitude = ride.location?.latitude ?: 0.0,
                longitude = ride.location?.longitude ?: 0.0,
            ),
            sponsor = ride.sponsor?.let { mapRideSponsor(it) },
            isSensource = ride.isSensource,
        )
    }

    fun mapRideDetails(ride: RideApiModel): Ride {
        // Business rule:
        // We consider only the first ride type from the
        // list of ride types that the API returns
        val type = mapRideType(ride.rideType?.firstOrNull())

        return Ride(
            id = ride.id,
            name = ride.name,
            description = ride.description,
            type = type,
            parkSection = ride.parkSection,
            isFeatured = ride.isFeatured,
            isNew = ride.isNew,
            isRegularSeason = ride.isRegularSeason,
            isFeeRequired = ride.isFeeRequired,
            isFlashPassEligible = ride.isFlashPassEligible,
            flashPassUrl = ride.flashPassUrl,
            thumbnailUrl = ride.squareImageUrl ?: ride.thumbnailUrl.orEmpty(),
            coverImageUrl = ride.squareImageUrl ?: ride.images.first().imageUrl.orEmpty(),
            videoUri = ride.videoUri,
            waitTime = ride.waitTime,
            location = Location(
                latitude = ride.location?.latitude ?: 0.0,
                longitude = ride.location?.longitude ?: 0.0,
            ),
            tagLine = ride.tagLine,
            adaGuidelinesUri = ride.adaGuidelinesUri,
            rideInfoUri = ride.rideInfoUri,
            minimumHeight = ride.minimumHeight,
            minimumHeightDescription = ride.minimumHeightDisplay,
            thrillLevel = mapRideThrillLevel(ride.thrillLevel),
            rideAttributes = mapRideAttributes(ride.rideAttributes),
            status = mapRideStatus(ride.status),
            sponsor = ride.sponsor?.let { mapRideSponsor(it) },
            isLive = ride.isSensource,
        )
    }

    private fun mapRideSponsor(sponsorRide: SponsorApiModel) = Sponsor(
        logoUrl = sponsorRide.logo,
    )

    private fun mapRideStatus(statusApiModel: RideStatusApiModel): RideStatus {
        return when (statusApiModel) {
            RideStatusApiModel.OPEN -> RideStatus.OPEN
            RideStatusApiModel.CLOSED -> RideStatus.CLOSED
            RideStatusApiModel.TEMPORARILY_CLOSED -> RideStatus.TEMPORARILY_CLOSED
            RideStatusApiModel.CLOSED_FOR_SEASON -> RideStatus.CLOSED_FOR_SEASON
            RideStatusApiModel.TEMPORARILY_CLOSED_DUE_TO_WEATHER -> RideStatus.TEMPORARILY_CLOSED_DUE_TO_WEATHER
            RideStatusApiModel.COMING_SOON -> RideStatus.COMING_SOON
        }
    }

    private fun mapRideType(rideType: RideTypeApiModel?) = when (rideType) {
        RideTypeApiModel.THRILL -> RideType.THRILL
        RideTypeApiModel.FAMILY -> RideType.FAMILY
        RideTypeApiModel.KIDS -> RideType.KIDS
        RideTypeApiModel.FRIGHT_FEST -> RideType.FRIGHT_FEST
        RideTypeApiModel.WATER -> RideType.WATER
        RideTypeApiModel.MAZE -> RideType.MAZE
        RideTypeApiModel.SCARY -> RideType.SCARY
        RideTypeApiModel.HIP -> RideType.HIP
        RideTypeApiModel.HOLIDAY_ATTRACTION -> RideType.HOLIDAY_ATTRACTION
        else -> RideType.UNKNOWN
    }

    private fun mapRideAttributes(attributes: RideAttributesApiModel) = RideAttributes(
        duration = attributes.duration,
        elevation = attributes.elevation,
        introduced = attributes.introduced,
        manufacturer = attributes.manufacturer,
        topSpeed = attributes.topSpeed,
        trackLength = attributes.trackLength,
    )

    private fun mapRideThrillLevel(thrillLevel: RideThrillLevelApiModel) = when (thrillLevel) {
        RideThrillLevelApiModel.MAX -> RideThrillLevel.MAX
        RideThrillLevelApiModel.MODERATE -> RideThrillLevel.MODERATE
        RideThrillLevelApiModel.MILD -> RideThrillLevel.MILD
    }
}
