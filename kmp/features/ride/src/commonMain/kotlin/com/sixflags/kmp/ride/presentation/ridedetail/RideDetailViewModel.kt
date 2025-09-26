package com.sixflags.kmp.ride.presentation.ridedetail

import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.Ride
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.RideEvents.RideShareIntent
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkProvider.Companion.createDeepLinkToRide
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.ride.presentation.RideUiMapper
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.InitiateWayFinding
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Refresh
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.ResetNavigationState
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Retry
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterNotNull
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@ImmutableModel
class RideDetailViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val rideRepository: RideRepository,
    private val uiMapper: RideUiMapper,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val wayFindingHandler: WayFindingHandler,
    private val dynamicLinkGenerator: DynamicLinkGenerator,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<RideDetailState, RideDetailAction>() {

    override fun initialState(): RideDetailState = RideDetailState.initState()

    data class Args(
        val rideId: Int,
    )

    init {
        loadData()
    }

    private var observeDataJob: Job? = null
    private var currentRide: Ride? = null

    override fun onViewAction(action: RideDetailAction) {
        when (action) {
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.location,
                action.id,
            )

            is ResetNavigationState -> resetNavigationState()
            is Refresh -> loadData(isRefresh = true)
            is Retry -> loadData()
        }
    }

    private fun loadData(isRefresh: Boolean = false) {
        updateState { state ->
            state.copy(
                inProgress = !isRefresh,
                isRefreshing = isRefresh,
                errorMessage = null,
            )
        }

        stopObservingData()
        observeDataJob = launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                val isDirectionsEnabled =
                    park.hasInteractiveMap() && locationHandler.isCloseToLocation(park.location)
                rideRepository.getRideById(args.rideId)
                    .flatMap { it to isDirectionsEnabled }
                    .onSuccess { (ride, isDirectionsEnabled) ->
                        currentRide = ride
                        onRideDetailsRetrieved(park, ride, isDirectionsEnabled)
                    }.onError(::handleError)
            }
        }
    }

    private fun onRideDetailsRetrieved(park: Park, ride: Ride, isDirectionsEnabled: Boolean) {
        launchScope {
            val shareLink = createShareLink(parkId = park.id, ride = ride)
            updateState { state ->
                state.copy(
                    inProgress = false,
                    isRefreshing = false,
                    rideStatus = uiMapper.mapRideStatus(ride.status),
                    showDirectionsCta = isDirectionsEnabled,
                    detailsComponents = uiMapper.mapRideDetailsToComponentsList(park, ride),
                    shareUrl = shareLink ?: "",
                )
            }
        }
    }

    private suspend fun createShareLink(parkId: Int, ride: Ride): String? {
        val deepLink = createDeepLinkToRide(parkId, ride.id)
        val linkInfo = SocialMetaData(
            title = ride.name,
            description = ride.description.orEmpty(),
            thumbnailUrl = ride.thumbnailUrl,
        )
        return suspendCoroutine { continuation ->
            dynamicLinkGenerator.generateShortLink(
                deepLink = deepLink,
                linkMetaData = linkInfo,
                onGenerateSuccess = {
                    continuation.resume(it)
                },
                onGenerateFailure = {
                    continuation.resume(null)
                },
            )
        }
    }

    private fun initiateWayFinding(
        locationName: String,
        location: LocationUiModel,
        id: Int,
    ) {
        val destination = WayFindingLocation(
            name = locationName,
            latitude = location.latitude,
            longitude = location.longitude,
            id = id.toString(),
        )
        launchScope {
            wayFindingHandler.startWayFinding(to = destination)
        }
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = true,
            )
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = false,
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun stopObservingData() {
        if (observeDataJob != null) {
            observeDataJob?.cancel()
            observeDataJob = null
        }
    }

    fun sendRideShareIntentAnalyticsEvent() {
        analyticsHandler.logEvent(
            RideShareIntent(ride = currentRide!!),
        )
    }
}
