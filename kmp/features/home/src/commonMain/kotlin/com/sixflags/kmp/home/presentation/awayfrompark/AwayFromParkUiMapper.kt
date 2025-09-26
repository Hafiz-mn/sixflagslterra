package com.sixflags.kmp.home.presentation.awayfrompark

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_EVENTS_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_EVENTS_HEADER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWCAPTION_HOURS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWCAPTION_LOCATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWCONTENT_EXPLORECAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWMAYLIKE_HEADER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWYOURPARK_CAPTION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PARKSROWYOURPARK_HEADER
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.mapTimezoneIdToHours
import com.sixflags.kmp.core.utils.mapTimezoneIdToTimezoneShortName
import com.sixflags.kmp.core.utils.metersToKilometers
import com.sixflags.kmp.core.utils.metersToMiles
import com.sixflags.kmp.home.presentation.HomeUiMapper
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.CoasterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.EventsComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.ParksRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.SelectParkComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.ParkUiModel
import com.sixflags.kmp.home.presentation.mapAccessibilityLinks
import com.soywiz.klock.KlockLocale
import com.soywiz.klock.hours
import com.soywiz.klock.locale.french
import com.soywiz.klock.locale.spanish

internal class AwayFromParkUiMapper(
    private val locationHandler: LocationHandler,
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
    eventUiMapper: EventUiMapper,
) : HomeUiMapper(eventUiMapper) {

    fun mapComponentList(
        allParks: List<Park>,
        featuredParks: List<Park>,
        folios: List<Folio>,
        hasLocation: Boolean,
        currentLocation: Location?,
        fetchFeaturedEvents: (componentId: String) -> Unit,
        qmSID: String,
        qmUID: String,
    ): List<AwayFromParkContent> {
        return if (folios.isEmpty()) {
            buildNoTicketContentList(
                allParks = allParks,
                featuredParks = featuredParks,
                hasLocation = hasLocation,
                currentLocation = currentLocation,
                fetchFeaturedEvents = fetchFeaturedEvents,
                qmSID = qmSID,
                qmUID = qmUID,
            )
        } else {
            buildWithTicketContentList(
                allParks = allParks,
                featuredParks = featuredParks,
                folios = folios,
                currentLocation = currentLocation,
                fetchFeaturedEvents = fetchFeaturedEvents,
                qmSID = qmSID,
                qmUID = qmUID,
            )
        }
    }

    private fun buildNoTicketContentList(
        allParks: List<Park>,
        featuredParks: List<Park>,
        hasLocation: Boolean,
        currentLocation: Location?,
        fetchFeaturedEvents: (componentId: String) -> Unit,
        qmSID: String,
        qmUID: String,
    ): List<AwayFromParkContent> {
        val parkUiModels = mapParks(
            parks = if (hasLocation) allParks else featuredParks,
            showMap = false,
            currentLocation = currentLocation,
            qmSID = qmSID,
            qmUID = qmUID,
        ).take(MAX_CAROUSEL_ITEMS)
        val componentList = mutableListOf(
            TicketPassComponent(isStartBlock = true, isEndBlock = false),
            ParksRowComponent(
                isEndBlock = true,
                parks = parkUiModels,
                inProgress = false,
                errorMessage = null,
                title = getString(AWAYFROMPARK_PARKSROWMAYLIKE_HEADER),
                caption = getString(AWAYFROMPARK_PARKSROWCONTENT_EXPLORECAPTION),
                showSeeAllCta = true,
            ),
            EventsComponent(
                isStartBlock = true,
                inProgress = true,
                title = getString(AWAYFROMPARK_EVENTS_HEADER),
                subtitle = getString(AWAYFROMPARK_EVENTS_CAPTION),
                showSeeAllCta = false,
                events = emptyList(),
                errorMessage = null,
            ).also { fetchFeaturedEvents(it.id) },
        )
        if (hasLocation) {
            componentList.add(1, SelectParkComponent())
        }
        return componentList
    }

    private fun buildWithTicketContentList(
        allParks: List<Park>,
        featuredParks: List<Park>,
        folios: List<Folio>,
        currentLocation: Location?,
        fetchFeaturedEvents: (componentId: String) -> Unit,
        qmSID: String,
        qmUID: String,
    ): List<AwayFromParkContent> {
        val ticketParkIds = folios.map { it.homeParkId }.toSet()
        val myParksUiModels = allParks.filter { it.id in ticketParkIds }
            .map { mapPark(it, showMap = false, currentLocation, folios, qmSID, qmUID) }
        val featuredParksUiModels = mapParks(featuredParks, false, currentLocation, folios, qmSID, qmUID)
        return listOf(
            ParksRowComponent(
                isStartBlock = true,
                parks = myParksUiModels,
                inProgress = allParks.isEmpty(), // Only show progress if parks is empty
                errorMessage = null,
                title = getString(AWAYFROMPARK_PARKSROWYOURPARK_HEADER),
                caption = getString(AWAYFROMPARK_PARKSROWYOURPARK_CAPTION),
                showSeeAllCta = false,
            ),
            MyPassesComponent(
                isStartBlock = false,
                isEndBlock = false,
                passCount = folios.count(),
            ),
            CoasterComponent(),
            ParksRowComponent(
                isStartBlock = true,
                parks = featuredParksUiModels,
                inProgress = false,
                errorMessage = null,
                title = getString(AWAYFROMPARK_PARKSROWMAYLIKE_HEADER),
                caption = getString(AWAYFROMPARK_PARKSROWCONTENT_EXPLORECAPTION),
                showSeeAllCta = true,
            ),
            EventsComponent(
                inProgress = true,
                title = getString(AWAYFROMPARK_EVENTS_HEADER),
                subtitle = getString(AWAYFROMPARK_EVENTS_CAPTION),
                showSeeAllCta = false,
                events = emptyList(),
                errorMessage = null,
            ).also { fetchFeaturedEvents(it.id) },
        )
    }

    fun mapParks(
        parks: List<Park>,
        showMap: Boolean,
        currentLocation: Location? = null,
        folios: List<Folio> = emptyList(),
        qmSID: String,
        qmUID: String,
    ): List<ParkUiModel> = parks.map { park -> mapPark(park, showMap, currentLocation, folios, qmSID, qmUID) }

    private fun mapPark(
        park: Park,
        showMap: Boolean,
        currentLocation: Location? = null,
        folios: List<Folio>,
        qmSID: String,
        qmUID: String,
    ): ParkUiModel {
        val distance = currentLocation?.let { location ->
            locationHandler.getDistanceBetween(location, park.location)
        }

        val localizedDistance = when (localeProvider.getKlockLocale()) {
            KlockLocale.french, KlockLocale.spanish -> distance?.metersToKilometers()
            else -> distance?.metersToMiles()
        }

        val locationText = localizedDistance?.let {
            stringResolver.resolve(
                id = AWAYFROMPARK_PARKSROWCAPTION_LOCATION,
                args = arrayOf(it.toString(), park.city, park.stateAbv),
            )
        } ?: "${park.city}, ${park.stateAbv}"

        val openTimeText = park.openingHours?.let { hours ->
            val offsetInHours = mapTimezoneIdToHours(hours.timezoneId).hours
            stringResolver.resolve(
                id = AWAYFROMPARK_PARKSROWCAPTION_HOURS,
                args = arrayOf(
                    (hours.openUtc + offsetInHours).format(localeProvider.getDisplayTimeFormat()),
                    (hours.closeUtc + offsetInHours).format(localeProvider.getDisplayTimeFormat()),
                    mapTimezoneIdToTimezoneShortName(hours.timezoneId),
                ),
            )
        }

        val isPassAvailableForPark = folios.any { folio ->
            folio.parkIds.any { parkId -> parkId == park.id }
        }

        return ParkUiModel(
            parkId = park.id,
            name = park.name,
            state = park.state,
            isOpen = park.openingHours?.isParkOpen(dateTimeProvider.nowUtc()) ?: false,
            openTimeText = openTimeText,
            locationText = locationText,
            showMap = showMap,
            latitude = park.location.latitude,
            longitude = park.location.longitude,
            parkImageUrl = park.parkImageUrl,
            isPassAvailable = isPassAvailableForPark,
            accessibilityLinks = park.mapAccessibilityLinks(stringResolver, qmSID, qmUID),
        )
    }

    private fun getString(id: String): String = stringResolver.resolve(id)
}

private const val MAX_CAROUSEL_ITEMS = 5
