package com.sixflags.kmp.auth.presentation.splash

import com.sixflags.kmp.auth.domain.auth.AuthRepository
import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction.Retry
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingAction.SkipAppUpdate
import com.sixflags.kmp.auth.presentation.splash.model.SplashLoadingState
import com.sixflags.kmp.core.api.domain.flatMapSuspend
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.Onboarding
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.LocationHandler.Companion.IN_PARK_RADIUS
import kotlinx.coroutines.flow.first

@ImmutableModel
class SplashLoadingViewModel internal constructor(
    private val errorHandler: ErrorHandler,
    private val eventBus: EventBus,
    private val authRepository: AuthRepository,
    private val parkRepository: ParkRepository,
    private val onboardingRepository: OnboardingRepository,
    private val locationHandler: LocationHandler,
    remoteConfigHelper: RemoteConfigHelper,
) : SalientViewModel<SplashLoadingState, SplashLoadingAction>() {

    override fun initialState(): SplashLoadingState = SplashLoadingState.initState()

    override fun onViewAction(action: SplashLoadingAction) {
        when (action) {
            Retry -> loadData()
            SkipAppUpdate -> skipAppUpdate()
        }
    }

    init {
        if (remoteConfigHelper.isAppUpdateRequired()) {
            updateState { state ->
                state.copy(
                    attemptForcedAppUpdate = true,
                )
            }
        } else {
            loadData()
        }
    }

    private fun skipAppUpdate() {
        updateState { state ->
            state.copy(
                attemptForcedAppUpdate = false,
            )
        }
        loadData()
    }

    private fun loadData() {
        updateState { state -> state.copy(error = null) }
        launchScope {
            authRepository.authenticate()
                .flatMapSuspend {
                    parkRepository.observeParksByLocation(radius = IN_PARK_RADIUS, maxLimit = 1)
                        .first()
                }
                .onSuccess { parks -> onDataLoaded(parks) }
                .onError(::handleError)
        }
    }

    private suspend fun onDataLoaded(parks: List<Park>) {
        val hasLocationEnabled = locationHandler.hasLocationPermission()
        val hasOnboarded = onboardingRepository.hasOnboarded()
        when {
            !hasOnboarded -> sendOnboardingEvent()
            hasLocationEnabled -> onLocationEnabled(parks)
            else -> sendAwayFromParkEvent()
        }
    }

    private suspend fun onLocationEnabled(parks: List<Park>) {
        if (parks.isNotEmpty()) {
            sendParkHomeEvent(parkId = parks.first().id)
        } else {
            sendAwayFromParkEvent()
        }
    }

    private suspend fun sendOnboardingEvent() {
        eventBus.sendEvent(RootDestinationChange(destination = Onboarding))
    }

    private suspend fun sendAwayFromParkEvent() {
        eventBus.sendEvent(RootDestinationChange(destination = AwayFromPark))
    }

    private suspend fun sendParkHomeEvent(parkId: Int) {
        parkRepository.setSelectedPark(parkId)
        eventBus.sendEvent(RootDestinationChange(destination = ParkHome(parkId)))
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                error = errorHandler.getErrorMessage(error),
            )
        }
    }
}
