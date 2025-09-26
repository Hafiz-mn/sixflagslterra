package com.sixflags.kmp.show.presentation.showdetail

import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ShowEvents.ShowDetailViewed
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkProvider.Companion.createDeepLinkToShow
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.show.presentation.ShowUiMapper
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.InitiateWayFinding
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.ResetNavigationState
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.Retry
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailState
import kotlinx.coroutines.flow.filterNotNull
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@ImmutableModel
class ShowDetailViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val showRepository: ShowRepository,
    private val uiMapper: ShowUiMapper,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val wayFindingHandler: WayFindingHandler,
    private val dynamicLinkGenerator: DynamicLinkGenerator,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<ShowDetailState, ShowDetailAction>() {

    override fun initialState() = ShowDetailState.initState()

    data class Args(
        val showId: Int,
    )

    init {
        loadData()
    }

    override fun onViewAction(action: ShowDetailAction) {
        when (action) {
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.location,
                action.id,
            )

            is ResetNavigationState -> resetNavigationState()
            is Retry -> loadData()
        }
    }

    private fun loadData() {
        updateState { state ->
            state.copy(
                inProgress = true,
                errorMessage = null,
            )
        }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                val isDirectionsEnabled =
                    park.hasInteractiveMap() && locationHandler.isCloseToLocation(park.location)
                showRepository.getShowById(args.showId).flatMap { it to isDirectionsEnabled }
                    .onSuccess { (show, isDirectionsEnabled) ->
                        onShowDetailsRetrieved(park, show, isDirectionsEnabled)
                    }.onError(::handleError)
            }
        }
    }

    private fun onShowDetailsRetrieved(park: Park, show: Show, isDirectionsEnabled: Boolean) {
        launchScope {
            val shareLink = createShareLink(parkId = park.id, show = show)
            updateState { state ->
                state.copy(
                    inProgress = false,
                    isDirectionsEnabled = isDirectionsEnabled && show.location != null,
                    showDetailContent = uiMapper.mapShow(show),
                    shareUrl = shareLink ?: "",
                )
            }
            analyticsHandler.logEvent(
                ShowDetailViewed(
                    parkId = park.id,
                    parkName = park.name,
                    showId = show.id,
                    showName = show.name,
                ),
            )
        }
    }

    private suspend fun createShareLink(parkId: Int, show: Show): String? {
        val deepLink = createDeepLinkToShow(parkId, show.id)
        val linkInfo = SocialMetaData(
            title = show.name,
            description = show.description.orEmpty(),
            thumbnailUrl = show.imageUrl,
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
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }
}
