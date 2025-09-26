package com.sixflags.kmp.map.presentation.map

import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.map.model.MapLocation
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MAP_FILTERSPILL_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MAP_YOURLOCATION_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDES_WAITTIME
import com.sixflags.kmp.core.ui.extensions.generateHumanReadableDate
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.EVENT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RESTAURANT
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.RIDE
import com.sixflags.kmp.map.presentation.map.model.MapLocationTypeUiModel.SHOP
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.RichMapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel.SimpleMapLocationUiModel

internal class MapUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
) {

    fun mapRestaurant(restaurant: Restaurant): RichMapLocationUiModel {
        return RichMapLocationUiModel(
            id = restaurant.id,
            type = RESTAURANT,
            captionText = restaurant.cuisines.joinToString(", ") { it.labelText(stringResolver) },
            imageUrl = restaurant.thumbnailUrl,
            titleText = restaurant.name,
            subtitleText = "",
            entrance = LocationUiModel(
                latitude = restaurant.location.latitude,
                longitude = restaurant.location.longitude,
            ),
        )
    }

    fun mapRide(ride: Ride): RichMapLocationUiModel {
        return RichMapLocationUiModel(
            id = ride.id,
            type = RIDE,
            captionText = ride.type.labelText(stringResolver),
            imageUrl = ride.thumbnailUrl,
            titleText = ride.name,
            subtitleText = mapRideWaitTime(ride = ride),
            entrance = LocationUiModel(
                latitude = ride.location.latitude,
                longitude = ride.location.longitude,
            ),
        )
    }

    private fun mapRideWaitTime(ride: Ride): String {
        return ride.waitTime?.let { waitTime ->
            stringResolver.resolve(
                id = RIDES_WAITTIME,
                args = arrayOf(waitTime),
            )
        }.orEmpty()
    }

    fun mapEvent(event: EventPreview): RichMapLocationUiModel {
        return RichMapLocationUiModel(
            id = event.id,
            type = EVENT,
            captionText = event.description.orEmpty(), // TODO: fix this; description is too long for a caption
            imageUrl = event.thumbnailUrl,
            titleText = event.name,
            subtitleText = event.date.generateHumanReadableDate(
                dateTimeProvider,
                stringResolver,
                localeProvider,
            ),
            entrance = LocationUiModel(
                latitude = event.location?.latitude ?: 0.0, // TODO: cleanup logic
                longitude = event.location?.longitude ?: 0.0, // TODO: cleanup logic
            ),
            url = event.eventUrl,
        )
    }

    fun mapShop(shop: Shop): RichMapLocationUiModel {
        return RichMapLocationUiModel(
            id = shop.id,
            type = SHOP,
            captionText = "", // TODO: update with shop category name
            imageUrl = shop.thumbnailUrl,
            titleText = shop.name,
            subtitleText = "",
            entrance = LocationUiModel(
                latitude = shop.location.latitude,
                longitude = shop.location.longitude,
            ),
        )
    }

    fun mapLocation(location: MapLocation): SimpleMapLocationUiModel {
        return SimpleMapLocationUiModel(
            id = location.id,
            imageUrl = location.icon,
            titleText = location.name,
            entrance = LocationUiModel(
                latitude = location.coordinates.latitude,
                longitude = location.coordinates.longitude,
            ),
        )
    }

    fun getCurrentLocationLabel(): String {
        return stringResolver.resolve(MAP_YOURLOCATION_LABEL)
    }

    fun generateFiltersPillText(selectedIds: List<Int>): String {
        return stringResolver.resolve(MAP_FILTERSPILL_LABEL, arrayOf(selectedIds.size.toString()))
    }
}
