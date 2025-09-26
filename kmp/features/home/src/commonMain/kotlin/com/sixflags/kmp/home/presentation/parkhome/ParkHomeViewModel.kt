package com.sixflags.kmp.home.presentation.parkhome

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.extensions.firstInstanceOfOrNull
import com.sixflags.kmp.core.extensions.insertWhen
import com.sixflags.kmp.core.extensions.removeWhere
import com.sixflags.kmp.core.extensions.updateWhere
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.EventAnalyticsEvents.EventViewIntent
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.ParkViewed
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GENERAL_ERROR_CONTENTLOADFAIL
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.extensions.toRideType
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.app.ParkUrlProvider
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.util.RestaurantFilterHandler
import com.sixflags.kmp.core.util.RideFilterHandler
import com.sixflags.kmp.core.utils.DeviceLanguage
import com.sixflags.kmp.core.utils.GamingReservationHandler
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.home.presentation.mapAccessibilityLinks
import com.sixflags.kmp.home.presentation.mapPassesUiModel
import com.sixflags.kmp.home.presentation.model.MAX_CAROUSEL_ITEMS
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.InitiateWayFinding
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.RefreshHours
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ReloadContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ResetNavigationState
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.SelectGamingReservation
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.SelectRideType
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.EventsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RestaurantsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RidesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShopsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShowsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeState
import com.sixflags.kmp.home.presentation.parkhome.model.RestaurantUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.RideUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShopUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShowUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

@Suppress("LargeClass", "TooManyFunctions", "LongParameterList")
@ImmutableModel
class ParkHomeViewModel internal constructor(
    private val locationHandler: LocationHandler,
    private val parkRepository: ParkRepository,
    private val passRepository: PassRepository,
    private val eventRepository: EventRepository,
    private val rideRepository: RideRepository,
    private val restaurantRepository: RestaurantRepository,
    private val gamingRepository: GamingRepository,
    private val mapRepository: MapRepository,
    private val wayFindingHandler: WayFindingHandler,
    private val uiMapper: ParkHomeUiMapper,
    private val stringResolver: StringResolver,
    private val retailRepository: RetailRepository,
    private val showRepository: ShowRepository,
    private val rideFilterHandler: RideFilterHandler,
    private val restaurantFilterHandler: RestaurantFilterHandler,
    private val gamingReservationHandler: GamingReservationHandler,
    private val analyticsHandler: AnalyticsHandler,
    private val settingsDao: SettingsDao,
    private val localeProvider: LocaleProvider,
) : SalientViewModel<ParkHomeState, ParkHomeAction>() {
    private var hasScreenLoaded: Boolean = false
    private var observeGamingJob: Job? = null
    private lateinit var currentPark: Park
    private var userIsInPark: Boolean = false
    private var qmSID: String = ""
    private var qmUID: String = ""

    init {
        getSessionData()
        observeData()
    }

    fun logEventViewedAnalyticsEvent(uiModel: EventUiModel) {
        val event = EventViewIntent(
            parkName = currentState.parkName,
            parkId = currentState.parkId,
            eventId = uiModel.id,
            eventName = uiModel.name,
        )
        analyticsHandler.logEvent(event)
    }

    override fun initialState(): ParkHomeState = ParkHomeState.initState()

    override fun onViewAction(action: ParkHomeAction) {
        return when (action) {
            is ReloadContent -> reload(action.contentId)
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.locationLat,
                action.locationLong,
                action.rideId,
            )

            is SelectRideType -> selectRideType(action.rideType)
            is SelectGamingReservation -> onSelectGamingReservation(action.id)
            is ParkHomeAction.SelectMobileFoodOrderingFilter -> selectMobileFoodOrderingFilters()
            is ParkHomeAction.DismissSpeedySheet -> dismissSpeedySheet()
            is ParkHomeAction.OpenSpeedySheet -> openSpeedySheet()
            is ParkHomeAction.OpenSpeedyDialog -> openSpeedyDialog(
                action.mediaNumber,
                action.navigateToSeasonUrl,
            )

            ResetNavigationState -> resetNavigationState()
            RefreshHours -> refreshParkHours()
        }
    }

    private fun selectMobileFoodOrderingFilters() {
        selectRestaurantType(
            RestaurantFilterType.MOBILE_FOOD_ORDERING,
        )
        selectRestaurantType(
            RestaurantFilterType.DINING_PASS,
        )
    }

    private fun dismissSpeedySheet() {
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
                displaySpeedySheet = false,
            )
        }
    }

    private fun openSpeedySheet() {
        updateState { state ->
            state.copy(
                displaySpeedySheet = true,
            )
        }
    }

    private fun openSpeedyDialog(
        mediaNumber: String,
        navigateToSpeedySeasonUrl: () -> Unit,
    ) {
        updateState { state ->
            state.copy(
                dialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(StringAssetIdentifiers.SPEEDYPASS_ALERT_TITLE),
                    message = stringResolver.resolve(
                        StringAssetIdentifiers.SPEEDYPASS_ALERT_CONTENT,
                        arrayOf(mediaNumber),
                    ),
                    primaryAction = navigateToSpeedySeasonUrl,
                    secondaryAction = ::onCancelNavigateBack,
                ),
            )
        }
    }

    private fun onCancelNavigateBack() {
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
            )
        }
    }

    private fun refreshParkHours() {
        // Updates the header component which will recalculate if the park is open or not, based
        // on the parks opening hours and the current timestamp
        launchScope {
            parkRepository.getSelectedPark().onSuccess { park ->
                setHeaderState(
                    park = park,
                    hasPasses = !currentState.showUploadPassCta,
                )
            }
            // Also refresh the parks to ensure we have the most up to date Park data from API.
            parkRepository.refreshParks()
        }
    }

    private fun onSelectGamingReservation(id: Long) {
        launchScope {
            gamingReservationHandler.postSelectedReservationId(id)
        }
    }

    private fun observeGamingReservations() {
        if (observeGamingJob == null) {
            observeGamingJob = launchScope {
                gamingRepository.observeUpcomingReservations().collect(::onGamingReservationsChange)
            }
        }
    }

    private fun observeData() {
        launchScope {
            combine(
                flow = parkRepository.observeSelectedPark().filterNotNull().distinctUntilChanged(),
                flow2 = passRepository.observeFolios().distinctUntilChanged(),
                flow3 = gamingRepository.observeReservations().distinctUntilChanged(),
            ) { park, folios, gamingReservations ->
                userIsInPark =
                    park.hasInteractiveMap() && locationHandler.isCloseToLocation(park.location)
                onDataChange(
                    park = park,
                    folios = folios.filter { folio -> park.id in folio.parkIds && folio.isFolioActive },
                    gamingReservations = gamingReservations,
                    isWayFindingAvailable = userIsInPark,
                )
                observeGamingReservations()
            }.collect()
        }

        // Refresh parks when screen first loads
        parkRepository.refreshParks()
    }

    private fun onDataChange(
        park: Park,
        folios: List<Folio>,
        gamingReservations: List<GamingReservation>,
        isWayFindingAvailable: Boolean,
    ) {
        val hasParkChanged = !this::currentPark.isInitialized || currentPark.id != park.id
        currentPark = park

        setHeaderState(
            park = park,
            hasPasses = folios.isNotEmpty() || gamingReservations.isNotEmpty(),
        )

        val hasDisplayedMapBanner = mapRepository.hasDisplayedBanner(park.id).result == true

        val componentList = uiMapper.buildComponentBlocks(
            park = park,
            showMapBanner = !hasDisplayedMapBanner,
            totalPassCount = folios.count() + gamingReservations.count(),
            gamingReservations = gamingReservations,
            fetchFeaturedRides = { contentId ->
                fetchFeaturedRides(park.id, contentId, isWayFindingAvailable)
            },
            fetchFeaturedEvents = { contentId ->
                fetchFeaturedEvents(park.id, contentId)
            },
            fetchFeaturedRestaurants = { contentId ->
                fetchFeaturedRestaurants(park.id, contentId)
            },
            fetchFeaturedShops = { contentId ->
                fetchFeaturedShops(park.id, contentId, isWayFindingAvailable)
            },
            fetchFeaturedShows = { contentId ->
                fetchFeaturedShows(park.id, contentId)
            },
            // If the park has changed, we do not want to keep the existing content items
            existingComponentList = if (hasParkChanged) emptyList() else currentState.contentItems,
        )

        updateState { state ->
            state.copy(
                contentItems = uiMapper.mapContentAddOns(componentList, qmSID, qmUID),
                accessibilityLinks = park.mapAccessibilityLinks(stringResolver, qmSID, qmSID),
                listFolios = mapPassesUiModel(folios),
                speedyDailyStoreUrl = addTrackingParams(
                    park.speedyDailyStoreUrl,
                    qmUID,
                    qmSID,
                ),
                speedySeasonStoreUrl = addTrackingParams(
                    park.speedySeasonStoreUrl,
                    qmUID,
                    qmSID,
                ),
                hasSpeedyLogoAccess = park.hasSpeedyLogoAccess,
                showBlackFridayBanner = false,
                showPromotionBanner = park.promotionBanner?.isPromotionBannerActive ?: false,
            )
        }

        if (hasParkChanged && !hasScreenLoaded) {
            hasScreenLoaded = true
            mapRepository.setDisplayedBanner(park.id)
            restaurantRepository.clearInMemoryRestaurantCache()
        }

        analyticsHandler.logEvent(
            ParkViewed(
                parkId = park.id,
                parkName = park.name,
            ),
        )
    }

    private fun onGamingReservationsChange(reservations: List<GamingReservation>) {
        val uiModels = reservations.map(uiMapper::mapGamingReservation)
        val currentUpcomingReservations =
            currentState.contentItems.firstInstanceOfOrNull<GamingReservationComponent>()?.gamingReservationList?.size
                ?: 0

        val numberOfCompletedReservations =
            (currentUpcomingReservations - reservations.size).coerceAtLeast(0)

        updateState { state ->
            val updatedContent = state.contentItems
                // Change state of passes component depending on whether we have reservations or not.
                // If we do, the passes component is no longer a starting block, otherwise it is
                // a starting block.
                .updateWhere(
                    predicate = { it is MyPassesComponent },
                    transform = {
                        val passesComponent = (it as MyPassesComponent)
                        val newCount =
                            (it.passCount - numberOfCompletedReservations).coerceAtLeast(0)

                        if (newCount > 0) {
                            passesComponent.copy(
                                isStartBlock = reservations.isEmpty(),
                                passCount = newCount,
                            )
                        } else {
                            TicketPassComponent(isStartBlock = true)
                        }
                    },
                )
                // Update the reservations component, if there is one.
                .updateWhere(
                    predicate = { it is GamingReservationComponent },
                    transform = {
                        (it as GamingReservationComponent).copy(
                            gamingReservationList = uiModels,
                        )
                    },
                )
                // Remove the reservations component if we no longer have any reservations.
                .removeWhere { it is GamingReservationComponent && reservations.isEmpty() }
                // If we have gaming reservations and the component has not already been added
                // then add to the list of items.
                .insertWhen(
                    predicate = {
                        state.contentItems.isNotEmpty() && reservations.isNotEmpty() && state.contentItems.none {
                            it is GamingReservationComponent
                        }
                    },
                    index = 1,
                    item = GamingReservationComponent(
                        inProgress = false,
                        isStartBlock = true,
                        errorMessage = null,
                        gamingReservationList = reservations.map(uiMapper::mapGamingReservation),
                    ),
                )
            state.copy(
                contentItems = updatedContent,
            )
        }
    }

    private fun setHeaderState(
        park: Park,
        hasPasses: Boolean,
    ) {
        updateState { state ->
            state.copy(
                parkId = park.id,
                parkName = park.name,
                isOpen = uiMapper.isParkOpen(park),
                parkHoursText = uiMapper.generateParkHours(park),
                showUploadPassCta = !hasPasses,
                parkHoursUrl = ParkUrlProvider.getParkHoursUrl(
                    parkId = park.id,
                    isFrench = localeProvider.getDeviceLanguage() == DeviceLanguage.FRENCH,
                ),
                parkBlackFridayUrl = addTrackingParams(
                    ParkUrlProvider.getBlackFridaySalesUrl(
                        park.id,
                    ),
                    qmUID,
                    qmSID,
                ),
                chatUrl = park.chatUrl,
            )
        }
    }

    private fun reload(contentId: String) {
        launchScope {
            val isWayFindingAvailable =
                locationHandler.isCloseToLocation(currentPark.location) && currentPark.hasInteractiveMap()
            reloadContent(contentId, isWayFindingAvailable)
        }
    }

    private fun reloadContent(
        contentId: String,
        isWayFindingAvailable: Boolean,
    ) {
        val contentItems = currentState.contentItems.toMutableList()
        val contentBlockIndex = contentItems.indexOfFirst { it.id == contentId }
        if (contentBlockIndex != NO_INDEX) {
            val updatedBlock = when (val contentBlock = contentItems[contentBlockIndex]) {
                is ParkHomeContent.PromotionComponent -> {
                    contentBlock.copy(
                        urlButton = addTrackingParams(
                            contentBlock.urlButton,
                            qmUID,
                            qmSID,
                        ),
                    )
                }

                is RestaurantsComponent -> {
                    fetchFeaturedRestaurants(currentState.parkId, contentBlock.id)
                    contentBlock.copy(inProgress = true, errorMessage = null)
                }

                is EventsComponent -> {
                    fetchFeaturedEvents(currentState.parkId, contentBlock.id)
                    contentBlock.copy(inProgress = true, errorMessage = null)
                }

                is RidesComponent -> {
                    fetchFeaturedRides(
                        parkId = currentState.parkId,
                        contentId = contentBlock.id,
                        isWayFindingAvailable = isWayFindingAvailable,
                    )
                    contentBlock.copy(inProgress = true, errorMessage = null)
                }

                is ShowsComponent -> {
                    fetchFeaturedShows(parkId = currentState.parkId, contentId = contentBlock.id)
                    contentBlock.copy(inProgress = true, errorMessage = null)
                }

                is ShopsComponent -> {
                    fetchFeaturedShops(
                        parkId = currentState.parkId,
                        contentId = contentBlock.id,
                        isWayFindingAvailable = isWayFindingAvailable,
                    )
                    contentBlock.copy(inProgress = true, errorMessage = null)
                }

                else -> return
            }
            contentItems.removeAt(contentBlockIndex)
            contentItems.add(contentBlockIndex, updatedBlock)
        }
        updateState { state ->
            state.copy(
                contentItems = uiMapper.mapContentAddOns(contentItems, qmUID, qmSID),
            )
        }
    }

    private fun fetchFeaturedEvents(
        parkId: Int,
        contentId: String,
    ) {
        launchScope {
            eventRepository.getFeaturedEvents(parkId = parkId, maxLimit = MAX_CAROUSEL_ITEMS)
                .onSuccess { events ->
                    val uiModels = uiMapper.mapEvents(events = events)
                    updateEventsRowState(contentId, uiModels, error = null)
                }.onError { error ->
                    updateEventsRowState(contentId, emptyList(), error)
                }
        }
    }

    private fun updateEventsRowState(
        contentId: String,
        events: List<EventUiModel>,
        error: RepositoryError? = null,
    ) {
        val currentItems = currentState.contentItems.toMutableList()
        val contentIndex = currentItems.indexOfFirst { it.id == contentId }
        if (contentIndex != NO_INDEX) {
            val currentItem = currentItems[contentIndex] as EventsComponent
            if (events.isNotEmpty() || error != null) {
                currentItems[contentIndex] = currentItem.copy(
                    inProgress = false,
                    errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                    events = events,
                )
            } else {
                currentItems.removeAt(contentIndex)
            }
            updateState { state ->
                state.copy(contentItems = currentItems)
            }
        }
    }

    private fun fetchFeaturedRides(
        parkId: Int,
        contentId: String,
        isWayFindingAvailable: Boolean,
    ) {
        launchScope {
            rideRepository.getFeaturedRides(
                parkId = parkId,
                maxLimit = MAX_CAROUSEL_ITEMS,
            ).onSuccess { rides ->
                val uiModels = uiMapper.mapRides(rides, isWayFindingAvailable)
                updateRidesRowState(contentId, uiModels, null)
            }.onError { error ->
                updateRidesRowState(contentId, emptyList(), error)
            }
        }
    }

    private fun updateRidesRowState(
        contentId: String,
        rides: List<RideUiModel>,
        error: RepositoryError?,
    ) {
        updateContent<RidesComponent>(contentId) {
            it.copy(
                inProgress = false,
                errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                rides = rides,
            )
        }
    }

    private fun fetchFeaturedRestaurants(
        parkId: Int,
        contentId: String,
    ) {
        launchScope {
            restaurantRepository.getFeaturedRestaurantPreviews(
                parkId = parkId,
                maxLimit = MAX_CAROUSEL_ITEMS,
            ).onSuccess { restaurants ->
                val uiModels = uiMapper.mapRestaurants(restaurants)
                updateRestaurantsColumnState(contentId, uiModels, null)
            }.onError { error ->
                updateRestaurantsColumnState(contentId, emptyList(), error)
            }
        }
    }

    private fun updateRestaurantsColumnState(
        contentId: String,
        restaurants: List<RestaurantUiModel>,
        error: RepositoryError?,
    ) {
        val currentItems = currentState.contentItems.toMutableList()
        val contentIndex = currentItems.indexOfFirst { it.id == contentId }
        if (contentIndex != NO_INDEX) {
            val currentItem = currentItems[contentIndex] as RestaurantsComponent
            if (restaurants.isNotEmpty() || error != null) {
                currentItems[contentIndex] = currentItem.copy(
                    inProgress = false,
                    errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                    restaurants = restaurants,
                )
            } else {
                currentItems.removeAt(contentIndex)
            }
            updateState { state ->
                state.copy(
                    contentItems = currentItems,
                    showMobileFoodOrderingBanner = restaurants.any { it.hasMobileFoodOrdering } && userIsInPark,
                )
            }
        }
    }

    private fun fetchFeaturedShops(
        parkId: Int,
        contentId: String,
        isWayFindingAvailable: Boolean,
    ) {
        launchScope {
            retailRepository.getFeaturedShops(
                parkId = parkId,
                maxLimit = MAX_CAROUSEL_ITEMS,
            ).onSuccess { shops ->
                val uiModels = uiMapper.mapShops(shops, isWayFindingAvailable)
                updateShopsRowState(contentId, uiModels, null)
            }.onError { error ->
                updateShopsRowState(contentId, emptyList(), error)
            }
        }
    }

    private fun updateShopsRowState(
        contentId: String,
        shops: List<ShopUiModel>,
        error: RepositoryError?,
    ) {
        val currentItems = currentState.contentItems.toMutableList()
        val contentIndex = currentItems.indexOfFirst { it.id == contentId }
        if (contentIndex != NO_INDEX) {
            val currentItem = currentItems[contentIndex] as ShopsComponent
            if (shops.isNotEmpty() || error != null) {
                currentItems[contentIndex] = currentItem.copy(
                    inProgress = false,
                    errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                    shops = shops,
                )
            } else {
                currentItems.removeAt(contentIndex)
            }
            updateState { state ->
                state.copy(contentItems = currentItems)
            }
        }
    }

    private fun fetchFeaturedShows(
        parkId: Int,
        contentId: String,
    ) {
        launchScope {
            showRepository.getFeaturedShows(
                parkId = parkId,
                maxLimit = MAX_CAROUSEL_ITEMS,
            ).onSuccess { shows ->
                val uiModels = uiMapper.mapShows(shows)
                updateShowsRowState(contentId, uiModels, null)
            }.onError { error ->
                updateShowsRowState(contentId, emptyList(), error)
            }
        }
    }

    private fun updateShowsRowState(
        contentId: String,
        shows: List<ShowUiModel>,
        error: RepositoryError?,
    ) {
        val currentItems = currentState.contentItems.toMutableList()
        val contentIndex = currentItems.indexOfFirst { it.id == contentId }
        if (contentIndex != NO_INDEX) {
            val currentItem = currentItems[contentIndex] as ShowsComponent
            if (shows.isNotEmpty() || error != null) {
                currentItems[contentIndex] = currentItem.copy(
                    inProgress = false,
                    errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                    shows = shows,
                )
            } else {
                currentItems.removeAt(contentIndex)
            }
            updateState { state ->
                state.copy(contentItems = currentItems)
            }
        }
    }

    private fun initiateWayFinding(
        locationName: String,
        locationLat: Double,
        locationLong: Double,
        rideId: Int,
    ) {
        val location = WayFindingLocation(
            name = locationName,
            latitude = locationLat,
            longitude = locationLong,
            id = rideId.toString(),
        )
        launchScope {
            wayFindingHandler.startWayFinding(to = location)
        }
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = true,
            )
        }
    }

    private fun selectRideType(uiModel: RideTypeUiModel) {
        launchScope {
            rideFilterHandler.selectRideType(rideType = uiModel.toRideType())
        }
    }

    private fun selectRestaurantType(uiModel: RestaurantFilterType) {
        launchScope {
            restaurantFilterHandler.selectRestaurantOptionType(uiModel)
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = false,
            )
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : ParkHomeContent> updateContent(
        contentId: String,
        transform: (T) -> T,
    ) {
        val currentItems = currentState.contentItems.toMutableList()
        val contentIndex = currentItems.indexOfFirst { it.id == contentId }
        if (contentIndex != NO_INDEX) {
            val contentItem = currentItems[contentIndex] as T
            currentItems[contentIndex] = transform(contentItem)
        }
        updateState { state ->
            state.copy(contentItems = currentItems)
        }
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}

private const val NO_INDEX = -1
