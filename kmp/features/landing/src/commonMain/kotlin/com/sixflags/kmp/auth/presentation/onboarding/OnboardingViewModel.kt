package com.sixflags.kmp.auth.presentation.onboarding

import com.sixflags.kmp.auth.domain.onboarding.OnboardingRepository
import com.sixflags.kmp.auth.domain.onboarding.model.StepType.AWARENESS
import com.sixflags.kmp.auth.domain.onboarding.model.StepType.PERSONALIZATION
import com.sixflags.kmp.auth.domain.onboarding.model.ValuePropStep
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.Continue
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingAction.NotificationPermComplete
import com.sixflags.kmp.auth.presentation.onboarding.model.OnboardingState
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.OnboardingEvents.PreLocationPromptViewed
import com.sixflags.kmp.core.ui.analytics.events.OnboardingEvents.PreNotificationsPromptViewed
import com.sixflags.kmp.core.ui.analytics.events.OnboardingEvents.StartViewed
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.LocationHandler.Companion.IN_PARK_RADIUS
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach

@ImmutableModel
class OnboardingViewModel internal constructor(
    private val onboardingRepository: OnboardingRepository,
    private val eventBus: EventBus,
    private val parkRepository: ParkRepository,
    private val locationHandler: LocationHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<OnboardingState, OnboardingAction>() {

    private var hasLocationServicesEnabled: Boolean = false

    init {
        loadData()
    }

    override fun initialState(): OnboardingState = OnboardingState.initValue()

    private fun loadData() {
        launchScope {
            hasLocationServicesEnabled = locationHandler.hasLocationServicesEnabled()
            onboardingRepository.getValuePropSteps()
                .onSuccess { steps -> startOnboarding(steps = steps) }
        }
    }

    private fun startOnboarding(steps: List<ValuePropStep>) {
        updateState { state ->
            state.copy(
                valuePropSteps = steps,
            )
        }
        analyticsHandler.logEvent(StartViewed)
    }

    override fun onViewAction(action: OnboardingAction) {
        when (action) {
            Continue -> handleContinue()
            NotificationPermComplete -> onNotificationPermComplete()
            /* LocationPermComplete */
            else -> setOnboardingAsComplete()
        }
    }

    private fun handleContinue() {
        val currentIndex = currentState.currentValuePropIndex
        val currentStep = currentState.valuePropSteps[currentIndex]
        when {
            currentStep.type == AWARENESS -> {
                analyticsHandler.logEvent(PreNotificationsPromptViewed)
                updateState { state ->
                    state.copy(
                        shouldRequestNotificationPerms = true,
                    )
                }
            }

            currentStep.type == PERSONALIZATION && hasLocationServicesEnabled -> {
                analyticsHandler.logEvent(PreLocationPromptViewed)
                updateState { state ->
                    state.copy(
                        shouldRequestLocationPerms = true,
                    )
                }
            }

            currentStep.type == PERSONALIZATION && !hasLocationServicesEnabled -> {
                setOnboardingAsComplete()
            }

            else -> {
                val nextIndex = currentIndex.inc()
                updateState { state ->
                    state.copy(
                        currentValuePropIndex = nextIndex,
                    )
                }
            }
        }
    }

    private fun onNotificationPermComplete() {
        updateState { state ->
            state.copy(
                shouldRequestNotificationPerms = false,
                currentValuePropIndex = state.currentValuePropIndex.inc(),
            )
        }
    }

    private fun setOnboardingAsComplete() {
        setLoadingState()
        onboardingRepository.setOnboardingComplete()
        launchScope {
            if (!locationHandler.hasLocationPermission()) {
                sendRootDestChange(AwayFromPark)
            } else {
                parkRepository.observeParksByLocation(maxLimit = 1, radius = IN_PARK_RADIUS)
                    .onEach { results ->
                        results.onSuccess { parks ->
                            if (parks.isEmpty()) {
                                sendRootDestChange(AwayFromPark)
                            } else {
                                val parkId = parks.first().id
                                parkRepository.setSelectedPark(parkId)
                                sendRootDestChange(ParkHome(parkId))
                            }
                        }
                    }.collect()
            }
        }
    }

    private fun setLoadingState() {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }
    }

    private suspend fun sendRootDestChange(destination: RootDestination) {
        eventBus.sendEvent(RootDestinationChange(destination = destination))
    }
}
