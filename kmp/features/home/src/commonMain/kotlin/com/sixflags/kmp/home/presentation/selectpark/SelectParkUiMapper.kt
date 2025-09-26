package com.sixflags.kmp.home.presentation.selectpark

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SELECTPARK_CONTENT_CITYTEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SELECTPARK_CONTENT_DISTANCETOPARK
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.metersToKilometers
import com.sixflags.kmp.core.utils.metersToMiles
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.StateHeader
import com.soywiz.klock.KlockLocale
import com.soywiz.klock.locale.french
import com.soywiz.klock.locale.spanish

internal class SelectParkUiMapper(
    private val locationHandler: LocationHandler,
    private val stringResolver: StringResolver,
    private val localeProvider: LocaleProvider,
) {

    fun mapParks(
        parks: List<Park>,
        currentLocation: Location?,
    ): List<SelectParkItem> {
        val items = mutableListOf<SelectParkItem>()
        if (currentLocation == null) {
            parks.sortedBy { it.state }.groupBy { it.state }.forEach { (state, parks) ->
                items.add(StateHeader(state))
                items.addAll(
                    parks.map { park -> mapPark(park, currentLocation) },
                )
            }
            // Added hardcoded Savannah park
            items.add(
                SelectParkUiModel(
                    parkId = SAVANNAH_PARK_ID,
                    name = SAVANNAH_PARK_NAME,
                    distanceText = null,
                    locationText = SAVANNAH_PARK_LOCATION,
                    parkImageUrl = null,
                    isWaterPark = false,
                    latitude = 40.1419835,
                    longitude = -74.4342331,
                ),
            )
        } else {
            items.addAll(
                parks.map { park -> mapPark(park, currentLocation) },
            )
            // Added hardcoded Savannah park
            items.add(
                SelectParkUiModel(
                    parkId = SAVANNAH_PARK_ID,
                    name = SAVANNAH_PARK_NAME,
                    distanceText = null,
                    locationText = SAVANNAH_PARK_LOCATION,
                    parkImageUrl = null,
                    isWaterPark = false,
                    latitude = SAVANNAH_PARK_LAT,
                    longitude = SAVANNAH_PARK_LONG,
                ),
            )
        }
        return items
    }

    private fun mapPark(
        park: Park,
        currentLocation: Location?,
    ): SelectParkUiModel {
        val distance = currentLocation?.let { location ->
            locationHandler.getDistanceBetween(location, park.location)
        }

        val localizedDistance = when (localeProvider.getKlockLocale()) {
            KlockLocale.french, KlockLocale.spanish -> distance?.metersToKilometers()
            else -> distance?.metersToMiles()
        }

        return SelectParkUiModel(
            parkId = park.id,
            name = park.name,
            distanceText = localizedDistance?.let {
                stringResolver.resolve(SELECTPARK_CONTENT_DISTANCETOPARK, arrayOf(it.toString()))
            },
            locationText = stringResolver.resolve(
                id = SELECTPARK_CONTENT_CITYTEXT,
                args = arrayOf(park.city, park.stateAbv),
            ),
            parkImageUrl = park.thumbnailUrl,
            isWaterPark = park.isWaterPark,
            latitude = park.location.latitude,
            longitude = park.location.longitude,
        )
    }
}

private const val SAVANNAH_PARK_ID = 50
private const val SAVANNAH_PARK_NAME = "Savannah Sunset Resort and Spa"
private const val SAVANNAH_PARK_LOCATION = "Jackson, NJ"
private const val SAVANNAH_PARK_LAT = 40.1419835
private const val SAVANNAH_PARK_LONG = -74.4342331
