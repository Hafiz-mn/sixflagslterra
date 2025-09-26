package com.sixflags.kmp.ride.presentation

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.domain.ride.model.RideAttributes
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.ride.model.RideStatus
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_DURATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_ELEVATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_INTRODUCED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_LENGTH
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_MINHEIGHT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_THRILLLEVEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_STATS_TOPSPEED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDEDETAILS_WAITTIME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDES_WAITTIME
import com.sixflags.kmp.core.ui.extensions.filterLabelText
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.ride.presentation.model.RideUiModel
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.InfoComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsGridComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsListComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.TextComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.VideoComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatType
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatValue
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideTypeFilterUiModel

private const val DEFAULT_STATS_GRID_SPAN_SIZE = 2

internal class RideUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapRidePreview(ride: RidePreview) = RideUiModel(
        id = ride.id,
        name = ride.name,
        waitTime = ride.waitTime?.let { stringResolver.resolve(RIDES_WAITTIME, arrayOf(it)) },
        thumbnailUrl = ride.thumbnailUrl,
        isFeatured = ride.isFeatured,
        isFlashPassEligible = ride.isFlashPassEligible,
        type = mapRideType(ride.type),
        status = mapRideStatus(ride.status),
        sponsor = ride.sponsor?.toUiModel(stringResolver = stringResolver),
        isLive = ride.isSensource,
    )

    fun mapRideTypeToFilter(rideType: RideType) = RideTypeFilterUiModel(
        type = mapRideType(rideType),
        label = rideType.filterLabelText(stringResolver),
        isSelected = false,
    )

    fun mapRideType(rideType: RideType): RideTypeUiModel {
        return when (rideType) {
            RideType.THRILL -> RideTypeUiModel.THRILL
            RideType.FAMILY -> RideTypeUiModel.FAMILY
            RideType.KIDS -> RideTypeUiModel.KIDS
            RideType.FRIGHT_FEST -> RideTypeUiModel.FRIGHT_FEST
            RideType.WATER -> RideTypeUiModel.WATER
            RideType.MAZE -> RideTypeUiModel.MAZE
            RideType.SCARY -> RideTypeUiModel.SCARY
            RideType.HIP -> RideTypeUiModel.HIP
            RideType.HOLIDAY_ATTRACTION -> RideTypeUiModel.HOLIDAY_ATTRACTION
            RideType.UNKNOWN -> RideTypeUiModel.UNKNOWN
        }
    }

    fun mapRideTypeUiModel(rideType: RideTypeUiModel): RideType {
        return when (rideType) {
            RideTypeUiModel.THRILL -> RideType.THRILL
            RideTypeUiModel.FAMILY -> RideType.FAMILY
            RideTypeUiModel.KIDS -> RideType.KIDS
            RideTypeUiModel.FRIGHT_FEST -> RideType.FRIGHT_FEST
            RideTypeUiModel.WATER -> RideType.WATER
            RideTypeUiModel.MAZE -> RideType.MAZE
            RideTypeUiModel.SCARY -> RideType.SCARY
            RideTypeUiModel.HIP -> RideType.HIP
            RideTypeUiModel.HOLIDAY_ATTRACTION -> RideType.HOLIDAY_ATTRACTION
            RideTypeUiModel.UNKNOWN -> RideType.UNKNOWN
        }
    }

    fun mapRideDetailsToComponentsList(park: Park, ride: Ride) = listOfNotNull(
        mapRideDetailsToRideInfoComponent(park, ride),
        StatsListComponent(
            stats = mapRideDetailsToRideStats(ride),
            rideStatus = mapRideStatus(ride.status),
        ),
        ride.description?.let { TextComponent(it) },
        StatsGridComponent(
            span = DEFAULT_STATS_GRID_SPAN_SIZE,
            stats = mapRideAttributesToStats(ride.rideAttributes),
            rideStatus = mapRideStatus(ride.status),
        ),
        ride.videoUri?.let { VideoComponent(it) },
    )

    private fun mapRideDetailsToRideInfoComponent(park: Park, ride: Ride): InfoComponent {
        return InfoComponent(
            coverImageUrl = ride.coverImageUrl,
            name = ride.name,
            rideType = ride.type.labelText(stringResolver),
            isFlashPassEligible = ride.isFlashPassEligible,
            dailyFlashPassUrl = park.bookFlashPassUrl,
            oneShotFlashPassUrl = ride.flashPassUrl,
            waitTime = ride.waitTime?.let {
                stringResolver.resolve(RIDEDETAILS_WAITTIME, arrayOf(it))
            },
            parkSection = ride.parkSection,
            location = mapLocation(ride.location),
            rideStatus = mapRideStatus(ride.status),
            sponsor = ride.sponsor?.toUiModel(stringResolver = stringResolver),
            isLive = ride.isLive,
            id = ride.id,
        )
    }

    fun mapRideStatus(status: RideStatus): RideStatusUiModel {
        return when (status) {
            RideStatus.OPEN -> RideStatusUiModel.OPEN
            RideStatus.CLOSED -> RideStatusUiModel.CLOSED
            RideStatus.TEMPORARILY_CLOSED -> RideStatusUiModel.TEMPORARILY_CLOSED
            RideStatus.CLOSED_FOR_SEASON -> RideStatusUiModel.CLOSED_FOR_SEASON
            RideStatus.TEMPORARILY_CLOSED_DUE_TO_WEATHER -> RideStatusUiModel.TEMPORARILY_CLOSED_DUE_TO_WEATHER
            RideStatus.COMING_SOON -> RideStatusUiModel.COMING_SOON
        }
    }

    private fun mapRideDetailsToRideStats(ride: Ride): List<RideStatValue> {
        return listOfNotNull(
            RideStatValue(
                type = RideStatType.THRILL_LEVEL,
                label = stringResolver.resolve(RIDEDETAILS_STATS_THRILLLEVEL),
                value = ride.thrillLevel.labelText(stringResolver),
            ),
            ride.minimumHeightDescription?.let {
                RideStatValue(
                    type = RideStatType.MIN_HEIGHT,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_MINHEIGHT),
                    value = it,
                )
            },
        )
    }

    fun mapRideAttributesToStats(attributes: RideAttributes): List<RideStatValue> {
        return listOfNotNull(
            attributes.topSpeed?.let {
                RideStatValue(
                    type = RideStatType.TOP_SPEED,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_TOPSPEED),
                    value = it,
                )
            },
            attributes.elevation?.let {
                RideStatValue(
                    type = RideStatType.ELEVATION,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_ELEVATION),
                    value = it,
                )
            },
            attributes.trackLength?.let {
                RideStatValue(
                    type = RideStatType.LENGTH,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_LENGTH),
                    value = it,
                )
            },
            attributes.duration?.let {
                RideStatValue(
                    type = RideStatType.DURATION,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_DURATION),
                    value = it,
                )
            },
            attributes.introduced?.let {
                RideStatValue(
                    type = RideStatType.INTRODUCED,
                    label = stringResolver.resolve(RIDEDETAILS_STATS_INTRODUCED),
                    value = it,
                )
            },
        )
    }

    private fun mapLocation(location: Location) = LocationUiModel(
        latitude = location.latitude,
        longitude = location.longitude,
    )
}
