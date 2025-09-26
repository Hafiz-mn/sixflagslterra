package com.sixflags.kmp.map.presentation.map

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.park.model.ParkMap.Interactive
import com.sixflags.kmp.core.domain.park.model.ParkMap.Pdf
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.map.UiConstants.MARKER_ID_REGEX
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.map.domain.MapConstants.REF_DINING
import com.sixflags.kmp.map.domain.MapConstants.REF_EVENT
import com.sixflags.kmp.map.domain.MapConstants.REF_RIDE
import com.sixflags.kmp.map.domain.MapConstants.REF_SHOP
import com.sixflags.kmp.map.domain.MapConstants.generateMapCenterParam
import com.sixflags.kmp.map.domain.MapConstants.mapUrl
import com.sixflags.kmp.map.domain.MapConstants.mapUrlWithoutCenter
import com.sixflags.kmp.map.domain.MapConstants.wayFindingUrl
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.map.model.MapAction
import com.sixflags.kmp.map.presentation.map.model.MapAction.DeselectMarker
import com.sixflags.kmp.map.presentation.map.model.MapAction.InitiateWayFinding
import com.sixflags.kmp.map.presentation.map.model.MapAction.MarkerTapped
import com.sixflags.kmp.map.presentation.map.model.MapAction.RecenterMap
import com.sixflags.kmp.map.presentation.map.model.MapAction.UrlUpdated
import com.sixflags.kmp.map.presentation.map.model.MapLocationUiModel
import com.sixflags.kmp.map.presentation.map.model.MapState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class MapViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val mapRepository: MapRepository,
    private val restaurantRepository: RestaurantRepository,
    private val rideRepository: RideRepository,
    private val eventRepository: EventRepository,
    private val retailRepository: RetailRepository,
    private val wayFindingHandler: WayFindingHandler,
    private val locationHandler: LocationHandler,
    private val mapHandler: MapHandler,
    private val errorHandler: ErrorHandler,
    private val uiMapper: MapUiMapper,
) : SalientViewModel<MapState, MapAction>() {

    private var mapId: Int? = null
    private lateinit var selectedPark: Park

    private val markerIds = MutableStateFlow<Int?>(null)
    private val markerIdsFlow = markerIds.asStateFlow()

    private var hasLoaded: Boolean = false

    private var currentlyLoadedMapUrl: String = ""

    override fun initialState() = MapState.initState()

    init {
        setupMap()
    }

    private fun setupMap() {
        launchScope {
            // Safe double bang as there should always be
            // a selected park if the User has landed on the map screen
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                selectedPark = park
                when (val parkMap = park.parkMap) {
                    is Interactive -> {
                        mapId = parkMap.mapId
                        setupInteractiveMap()
                        setupObservation()
                    }

                    is Pdf -> setupPdfMap(parkMap.pdfUrl)
                    else -> setupImageMap(parkMap.imageUrl)
                }
            }
        }
    }

    private suspend fun setupInteractiveMap() {
        val defaultCategories = mapRepository.getDefaultCategories(mapId!!).result!!
        mapHandler.postSelectedCategories(defaultCategories)
    }

    private suspend fun setupObservation() {
        combine(
            flow = wayFindingHandler.locations(),
            flow2 = markerIdsFlow,
            flow3 = mapHandler.categories(),
        ) { location, markerId, categories ->
            onDataChanged(location, markerId, categories)
        }.collect()
    }

    private suspend fun onDataChanged(
        location: WayFindingLocation?,
        markerId: Int?,
        categories: List<Int>,
    ) {
        if (location == null) {
            if (markerId != null) {
                loadMarkerInfo(markerId = markerId)
            } else {
                loadMapForDisplay(categories = categories)
            }
        } else {
            loadWayFinding(location = location)
        }
    }

    private fun setupPdfMap(pdfUrl: String) {
        updateState { state ->
            state.copy(
                isPdfUrl = true,
                mapUrl = pdfUrl,
            )
        }
    }

    private fun setupImageMap(imageUrl: String) {
        updateState { state ->
            state.copy(
                shouldUseImageUrl = true,
                mapImageUrl = imageUrl,
            )
        }
    }

    private suspend fun loadMarkerInfo(markerId: Int) {
        updateState { state ->
            state.copy(
                isWayFindingMode = false,
                selectionInProgress = true,
            )
        }

        mapRepository.getMapLocation(mapId!!, markerId)
            .onSuccess { location -> hydrateSelectionInfo(markerId, location.referenceId) }
            .onError(::handleError)
    }

    private suspend fun loadMapForDisplay(categories: List<Int>) {
        val isUserInPark = locationHandler.isCloseToLocation(selectedPark.location)

        val mapUrl = if (isUserInPark) {
            val currentLocation = locationHandler.getLastKnownLocation()
            createMapUrl(anchorLocation = currentLocation)
        } else {
            createMapUrlForParkCenter()
        }

        // [MapHandler]#categories could potentially have Category IDs that we don't
        // consider as valid filter IDs (business rule: we only consider single-level
        // deep nested categories as valid). This call to `sanitizeCategories` filters
        // through the passed in list of IDs and makes sure that they match up with the
        // category IDs we support.
        val sanitizedCategories =
            mapRepository.sanitizeCategories(mapId!!, categories).result.orEmpty()

        updateState { state ->
            state.copy(
                isWayFindingMode = false,
                shouldExitWayFinding = false,
                mapUrl = mapUrl,
                displayFiltersPill = true,
                selectedMapLocation = null,
                filtersPillText = uiMapper.generateFiltersPillText(sanitizedCategories),
                showWayFindingCTA = isUserInPark, // Move into MapLocationUiModel
                showReCenterCTA = isUserInPark,
            )
        }
    }

    private suspend fun hydrateSelectionInfo(markerId: Int, referenceId: String) {
        if (referenceId.isEmpty()) {
            getMarkerInfo(markerId = markerId)
        } else {
            val type = referenceId.substringBefore("/")
            val id = referenceId.substringAfter("/")

            if (type == REF_RIDE) {
                getRideInfo(rideId = id.toInt())
                return
            }

            if (type == REF_DINING) {
                getRestaurantInfo(restaurantId = id.toInt())
                return
            }

            if (type == REF_EVENT) {
                getEventInfo(eventId = id.toInt())
                return
            }

            if (type == REF_SHOP) {
                getShopInfo(shopId = id.toInt())
                return
            }

            // Reset state if we receive a completely unknown reference ID
            updateState { state ->
                state.copy(
                    selectionInProgress = false,
                    selectedMapLocation = null,
                )
            }
        }
    }

    private suspend fun getMarkerInfo(markerId: Int) {
        mapRepository.getMapLocation(mapId!!, markerId).onSuccess { location ->
            val uiModel = uiMapper.mapLocation(location)
            setMapSelection(uiModel)
        }.onError(::handleError)
    }

    private suspend fun getRideInfo(rideId: Int) {
        rideRepository.getRideById(rideId).onSuccess { ride ->
            val uiModel = uiMapper.mapRide(ride)
            setMapSelection(uiModel)
        }.onError(::handleError)
    }

    private suspend fun getRestaurantInfo(restaurantId: Int) {
        restaurantRepository.getRestaurantById(restaurantId).onSuccess { restaurant ->
            val uiModel = uiMapper.mapRestaurant(restaurant)
            setMapSelection(uiModel)
        }.onError(::handleError)
    }

    private suspend fun getEventInfo(eventId: Int) {
        eventRepository.getEventById(eventId).onSuccess { event ->
            val uiModel = uiMapper.mapEvent(event)
            setMapSelection(uiModel)
        }.onError(::handleError)
    }

    private suspend fun getShopInfo(shopId: Int) {
        retailRepository.getShop(shopId).onSuccess { shop ->
            val uiModel = uiMapper.mapShop(shop)
            setMapSelection(uiModel)
        }.onError(::handleError)
    }

    private fun setMapSelection(uiModel: MapLocationUiModel) {
        updateState { state ->
            state.copy(
                selectionInProgress = false,
                selectedMapLocation = uiModel,
                errorMessage = null,
                displayFiltersPill = true,
            )
        }
    }

    private suspend fun loadWayFinding(location: WayFindingLocation) {
        val wayFindingUrl = createWayFindingUrl(location = location)
        updateState { state ->
            state.copy(
                isWayFindingMode = true,
                selectedMapLocation = null,
                mapUrl = wayFindingUrl,
                displayFiltersPill = false,
                showReCenterCTA = false,
            )
        }
    }

    private suspend fun createWayFindingUrl(location: WayFindingLocation): String {
        val isUserInPark = locationHandler.isCloseToLocation(selectedPark.location)
        return if (locationHandler.hasLocationPermission()) {
            val currentLocation = locationHandler.getLastKnownLocation()
            val currentWayFindingLocation = WayFindingLocation(
                name = uiMapper.getCurrentLocationLabel(),
                latitude = currentLocation.latitude,
                longitude = currentLocation.longitude,
            )
            wayFindingUrl(
                mapId = mapId!!,
                from = currentWayFindingLocation,
                to = location,
                hasLocationPermission = isUserInPark,
            )
        } else {
            wayFindingUrl(
                mapId = mapId!!,
                to = location,
                hasLocationPermission = isUserInPark,
            )
        }
    }

    override fun onViewAction(action: MapAction) {
        when (action) {
            is MarkerTapped -> handleMarkerTap(action.urlWithMarkerId)
            DeselectMarker -> resetMapUrl()
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.locationLat,
                action.locationLong,
            )

            is RecenterMap -> recenterMap()
            is UrlUpdated -> updateMapUrl(action.url)
            /* ExitWayFinding */
            else -> exitWayFinding()
        }
    }

    private fun handleMarkerTap(urlWithMarkerId: String) {
        launchScope {
            val newUrl = createSynchornizedUrl(urlWithMarkerId)

            updateState { state ->
                state.copy(
                    mapUrl = newUrl,
                )
            }

            val markerId = extractMarkerId(urlWithMarkerId).toInt()
            markerIds.emit(markerId)
        }
    }

    /**
     * Takes a map url with a certain set of categories IDs (say, [1, 2, 3]) and combines
     * it with the latest emission from [MapHandler]#categories (say, [3, 4, 5]) to generate
     * a synchronized URL that contains [1, 2, 3, 4, 5] as Category IDs. Additionally, also
     * posts an update to [MapHandler]#categories with the synchronized set of categories.
     */
    private suspend fun createSynchornizedUrl(incomingUrl: String): String {
        val incomingCategoriesQuery =
            CATEGORIES_REGEX.find(incomingUrl)!!.value.split("/").last()
        val incomingCategories = incomingCategoriesQuery.split(",").map { it.toInt() }
        val localCategories = mapHandler.categories().value
        val synchronizedCategories = (incomingCategories + localCategories).toSet().toList()
        mapHandler.postSelectedCategories(synchronizedCategories)
        val synchedQueryParam = generateCategoriesQuery(synchronizedCategories)
        return incomingUrl.replace(incomingCategoriesQuery, synchedQueryParam)
    }

    private fun extractMarkerId(urlWithMarkerId: String): String {
        // Assumes a marker id exists in the URL
        return MARKER_ID_REGEX.find(urlWithMarkerId)!!.value.split("/").last()
    }

    private fun resetMapUrl() {
        launchScope {
            markerIds.emit(null)
        }
    }

    private fun initiateWayFinding(
        locationName: String,
        locationLat: Double,
        locationLong: Double,
    ) {
        resetMapUrl()

        val location = WayFindingLocation(
            name = locationName,
            latitude = locationLat,
            longitude = locationLong,
        )
        launchScope {
            wayFindingHandler.startWayFinding(to = location)
        }
    }

    private fun exitWayFinding() {
        launchScope {
            // It is safe to assume here that the User is inside the selected
            // park and has provided location permissions to the application.
            val currentLocation = locationHandler.getLastKnownLocation()
            val mapUrl = createMapUrl(anchorLocation = currentLocation)

            updateState { state ->
                state.copy(
                    shouldExitWayFinding = true,
                    mapUrl = mapUrl,
                )
            }
            // Do not remove this `delay` of a hundred millis
            // It is in place to allow the UI to use `shouldExitWayFinding`'s
            // truthy value to execute javascript on the webview displaying
            // the map. Without this delay, variance in dismissal of way finding
            // UI was noticed.
            delay(100)
            wayFindingHandler.startWayFinding(to = null)
        }
    }

    private fun updateMapUrl(url: String) {
        currentlyLoadedMapUrl = url
    }

    private fun recenterMap() {
        launchScope {
            val isUserInPark = locationHandler.isCloseToLocation(selectedPark.location)
            if (isUserInPark) {
                // We extract categories from the currently loaded URL on the UI. This is important
                // for when we send back a state update with a new URL (with central coordinates),
                // it is important for it to have the same categories as the URL that is currently loaded.
                // If we don't do this, map markers randomly disappear on the UI due to a categories mismatch.
                val currentlyLoadedCategories =
                    CATEGORIES_REGEX.find(currentlyLoadedMapUrl)!!.value.split("/").last()
                val currentLocation = locationHandler.getLastKnownLocation()
                val newMapUrl = mapUrlWithoutCenter(
                    mapId = mapId!!,
                    categoriesQuery = currentlyLoadedCategories,
                    hasLocationPermission = isUserInPark,
                )
                val updatedUrl = newMapUrl + generateMapCenterParam(currentLocation)
                updateState { state ->
                    state.copy(
                        mapUrl = updatedUrl,
                    )
                }
            } else {
                // No-op
                // The recenter CTA would be hidden if the User is not in a Park
            }
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                selectionInProgress = false,
                selectedMapLocation = null,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    // Creates a URL to display an interactive map based on the passed
    // in [Location] value. The generated map URL uses the latest categories
    // emission from `MapHandler#categories`.
    private suspend fun createMapUrl(
        anchorLocation: Location,
    ): String {
        val selectedCategories = mapHandler.categories().value
        val categories = mapRepository.getAllCategories(mapId!!, selectedCategories).result
        val categoriesQuery = if (!categories.isNullOrEmpty()) {
            generateCategoriesQuery(categories)
        } else {
            generateCategoriesQuery(selectedCategories)
        }
        val isUserInPark = locationHandler.isCloseToLocation(selectedPark.location)
        return if (hasLoaded) {
            mapUrlWithoutCenter(
                mapId = mapId!!,
                categoriesQuery = categoriesQuery,
                hasLocationPermission = isUserInPark,
            )
        } else {
            hasLoaded = true
            mapUrl(
                mapId = mapId!!,
                categoriesQuery = categoriesQuery,
                center = anchorLocation,
                hasLocationPermission = isUserInPark,
            )
        }
    }

    // Helper function to generate a map url for the selected park anchored
    // to its center. In case, the center cannot be fetched, the map is centered
    // to the park's entrance location.
    private suspend fun createMapUrlForParkCenter(): String {
        val parkCenter = mapRepository.getMapCenter(mapId!!).result
        return if (parkCenter != null) {
            createMapUrl(anchorLocation = parkCenter)
        } else {
            // In case we fail to get a park's center, we load the
            // map anchored to the park's entrance location
            createMapUrl(anchorLocation = selectedPark.location)
        }
    }

    private fun generateCategoriesQuery(ids: List<Int>): String {
        return ids.joinToString(",")
    }

    override fun onCleared() {
        super.onCleared()
        mapRepository.clearCache()
    }
}

private val CATEGORIES_REGEX = Regex("\\bct/(\\d+,)*\\d+")
