package com.sixflags.kmp.home.presentation.awayfrompark

import com.sixflags.kmp.core.api.data.api.core.Endpoints.AFP_GUEST_SAFETY_URL
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.AwayFromParkEvents.PageViewed
import com.sixflags.kmp.core.ui.analytics.events.TermsEvents.GuestSafetyViewIntent
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.AWAYFROMPARK_PLANVISITACTION_GUESTSAFETY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GENERAL_ERROR_CONTENTLOADFAIL
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ExplorePark
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.RefreshContent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.RefreshLocationPermissions
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ReloadContent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.EventsComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkState
import com.sixflags.kmp.home.presentation.awayfrompark.model.copy
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks
import com.sixflags.kmp.home.presentation.model.MAX_CAROUSEL_ITEMS
import com.sixflags.kmp.home.presentation.model.ParkVisitLink
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach

@ImmutableModel
class AwayFromParkViewModel internal constructor(
    analyticsHandler: AnalyticsHandler,
    private val errorHandler: ErrorHandler,
    private val parkRepository: ParkRepository,
    private val locationHandler: LocationHandler,
    private val passRepository: PassRepository,
    private val uiMapper: AwayFromParkUiMapper,
    private val eventBus: EventBus,
    private val eventRepository: EventRepository,
    private val stringResolver: StringResolver,
    private val settingsDao: SettingsDao,
) : SalientViewModel<AwayFromParkState, AwayFromParkAction>() {
    private val folios = mutableListOf<Folio>()
    private var qmSID: String = ""
    private var qmUID: String = ""

    init {
        getSessionData()
        analyticsHandler.logEvent(PageViewed)
        observePasses()
    }

    override fun initialState(): AwayFromParkState = AwayFromParkState.initState()

    override fun onViewAction(action: AwayFromParkAction) {
        // Currently there is only 1 view action.
        // Removing an if/when statement improves unit test coverage
        when (action) {
            is ExplorePark -> navigateToPark(action.parkId)
            is RefreshContent -> launchScope { onFoliosChanged(folios) }
            is ReloadContent -> refreshContent(action.componentId)
            is RefreshLocationPermissions -> launchScope { onRefreshLocationPermission() }
            // Dismiss Location Banner
            else -> onDismissLocationBanner()
        }
    }

    private fun observePasses() {
        launchScope {
            passRepository.observeFolios().collect { folios ->
                onFoliosChanged(folios)
            }
        }
    }

    private suspend fun onRefreshLocationPermission() {
        val hasLocation = locationHandler.hasLocationPermission()
        updateState { state ->
            state.copy(showEnableLocation = !hasLocation)
        }
    }

    private suspend fun onFoliosChanged(folios: List<Folio>) {
        this.folios.clear()
        this.folios.addAll(folios)
        val hasLocation = locationHandler.hasLocationPermission()
        val currentLocation = if (hasLocation) locationHandler.getLastKnownLocation() else null
        setHeaderState(
            hasLocation = hasLocation,
            hasPass = folios.isNotEmpty(),
        )
        parkRepository.observeParksByLocation(refreshData = true)
            .onEach { results ->
                results.onSuccess { parks ->
                    onParksRetrieved(parks, hasLocation, folios, currentLocation)
                }.onError(::handleError)
            }.collect()
    }

    private fun setHeaderState(
        hasLocation: Boolean,
        hasPass: Boolean,
    ) {
        updateState { state ->
            state.copy(
                showViewPassesCta = hasPass,
                showUploadPassCta = !hasPass,
                showEnableLocation = !hasLocation,
            )
        }
    }

    private suspend fun onParksRetrieved(
        parks: List<Park>,
        hasLocation: Boolean,
        folios: List<Folio>,
        currentLocation: Location?,
    ) {
        val featuredParks = parkRepository.getFeaturedParks().result.orEmpty()
        val componentList =
            uiMapper.mapComponentList(
                allParks = parks,
                featuredParks = featuredParks,
                folios = folios.filter { folio -> folio.isFolioActive },
                hasLocation = hasLocation,
                currentLocation = currentLocation,
                fetchFeaturedEvents = ::fetchFeaturedEvents,
                qmSID = qmSID,
                qmUID = qmUID,
            )
        updateState { state ->
            state.copy(
                contentItems = componentList,
                accessibilityLinks =
                AccessibilityLinks(
                    accessibilityGuideUrl = null,
                    parkVisitLinks =
                    listOf(
                        ParkVisitLink(
                            labelText =
                            stringResolver.resolve(
                                AWAYFROMPARK_PLANVISITACTION_GUESTSAFETY,
                            ),
                            url = AFP_GUEST_SAFETY_URL,
                            analyticsEvent = GuestSafetyViewIntent,
                            tag = GUEST_SAFETY_TAG,
                        ),
                    ),
                ),
                safariAdventureUrl = SAFARI_PARK_URL,
            )
        }
    }

    private fun fetchFeaturedEvents(componentId: String) {
        toggleEventComponentLoadingState(componentId)
        launchScope {
            eventRepository.getFeaturedEvents(FEATURED_PARK_ID, maxLimit = MAX_CAROUSEL_ITEMS)
                .onSuccess { events ->
                    val uiModels = uiMapper.mapEvents(events)
                    updateEventsRowState(componentId, uiModels, null)
                }.onError { error -> updateEventsRowState(componentId, emptyList(), error) }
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
                currentItems[contentIndex] =
                    currentItem.copy(
                        inProgress = false,
                        errorMessage = error?.let { stringResolver.resolve(GENERAL_ERROR_CONTENTLOADFAIL) },
                        events = events,
                    )
            } else {
                currentItems.removeAt(contentIndex)
            }
            val lastContentItem = currentItems.removeLast().copy(isEndBlock = false)
            currentItems.add(lastContentItem)

            updateState { state ->
                state.copy(contentItems = currentItems)
            }
        }
    }

    private fun refreshContent(componentId: String) {
        when (currentState.contentItems.first { it.id == componentId }) {
            is EventsComponent -> fetchFeaturedEvents(componentId)
            else -> {} // Do nothing
        }
    }

    private fun toggleEventComponentLoadingState(id: String) {
        val items = currentState.contentItems.toMutableList()
        val componentIndex = items.indexOfFirst { it.id == id }
        if (componentIndex != NO_INDEX) {
            val updatedComponent =
                (currentState.contentItems[componentIndex] as EventsComponent).copy(
                    inProgress = true,
                    errorMessage = null,
                )
            items.removeAt(componentIndex)
            items.add(componentIndex, updatedComponent)
            updateState { state ->
                state.copy(
                    contentItems = items,
                )
            }
        }
    }

    private fun navigateToPark(parkId: Int) {
        launchScope {
            parkRepository.setSelectedPark(parkId)
            eventBus.sendEvent(
                RootDestinationChange(destination = ParkHome(parkId)),
            )
        }
    }

    private fun onDismissLocationBanner() {
        updateState { state ->
            state.copy(showEnableLocation = false)
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}

const val FEATURED_PARK_ID = 6 // Magic Mountain is used in this feature for featured events
private const val NO_INDEX = -1

// TODO: Try and move this to `UiTags`
// This has been put here temporarily as `UiTags` isn't accessible in this module
private const val GUEST_SAFETY_TAG = "auto_GuestSafety"
private const val SAFARI_PARK_URL = "https://www.sixflags.com/wildsafariadventure"
