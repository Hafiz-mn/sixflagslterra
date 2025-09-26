package com.sixflags.kmp.core.ui.presentation.app

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.api.data.api.core.sanitiseUrl
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestination.Splash
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.SavedStateWrapper
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction.ShowAwayFromPark
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction.ShowParkHome
import com.sixflags.kmp.core.ui.presentation.app.model.AppState
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.sessionManager.QMSessionManager
import com.sixflags.kmp.core.utils.DeviceLanguage
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.getFilteredEvents
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first

@Suppress("LongParameterList")
@ImmutableModel
class AppViewModel internal constructor(
    private val eventBus: EventBus,
    private val uiMapper: AppUiMapper,
    private val parkRepository: ParkRepository,
    private val passRepository: PassRepository,
    private val savedStateWrapper: SavedStateWrapper,
    private val gamingRepository: GamingRepository,
    private val qmSessionManager: QMSessionManager,
    private val settingsDao: SettingsDao,
    private val localeProvider: LocaleProvider,
) : SalientViewModel<AppState, AppAction>() {
    private var currentRootDest: RootDestination = Splash
    private val _rootDestination = MutableSharedFlow<RootDestination>()
    val rootDestination: Flow<RootDestination> = _rootDestination.asSharedFlow()
    private var qmSID: String = ""
    private var qmUID: String = ""

    init {
        getSessionData()
        collectEvents()
        loadData()
        savedStateWrapper.getValue<Int>(KEY_SELECTED_PARK)?.let {
            launchScope {
                parkRepository.setSelectedPark(it)
            }
        }
    }

    override fun initialState(): AppState = AppState.initState()

    override fun onViewAction(action: AppAction) {
        when (action) {
            ShowAwayFromPark -> launchScope { onRootDestinationChange(AwayFromPark) }
            is ShowParkHome -> onShowParkHome(action.parkId)
        }
    }

    private fun onShowParkHome(parkId: Int) {
        launchScope {
            parkRepository.setSelectedPark(parkId)
            onRootDestinationChange(ParkHome(parkId))
        }
    }

    /**
     * This is a bit of a hack. Seeing as we have a range of possible starting destinations, the ViewModel
     * in KMM is driving the state of this. Therefore when the `viewModel.rootDestination` changes, we
     * should change the root graph which is composed in the `MainNavHost`. However the issue here is when
     * the user changes park, the composable is already rendering `ParkHome` and therefore recomposition
     * doesn't happen as technically the value has _not_ changed.
     *
     * Therefore we introduce this `None` as a temporary placeholder, which will render a blank screen
     * before then updating to `ParkHome` again, triggering a recomposition of the UI.
     */
    private suspend fun onRootDestinationChange(newDestination: RootDestination) {
        // Whenever we have a new destination and it is of type `ParkHome`, we save the
        // new `parkId` using `savedStateWrapper`. This saved value can then be used in
        // case of process death to restore the user's selected park and hence the app's
        // state.
        when (newDestination) {
            is ParkHome -> {
                savedStateWrapper.setValue(KEY_SELECTED_PARK, newDestination.parkId)
                updateState { state ->
                    state.copy(
                        privacyPolicyUrl = addTrackingParams(
                            url = ParkUrlProvider.getPrivacyPolicyUrl(
                                parkId = newDestination.parkId,
                                isFrench = localeProvider.getDeviceLanguage() == DeviceLanguage.FRENCH,
                            ),
                            qmSID = qmSID,
                            qmUID = qmUID,
                        ),
                        termsOfUsePolicyUrl = addTrackingParams(
                            url = ParkUrlProvider.getTermsUrl(
                                parkId = newDestination.parkId,
                                isFrench = localeProvider.getDeviceLanguage() == DeviceLanguage.FRENCH,
                            ),
                            qmSID = qmSID,
                            qmUID = qmUID,
                        ),

                    )
                }
            }

            is AwayFromPark -> {
                parkRepository.clearSelectedPark()
            }

            else -> {}
        }

        // This seems a little odd, but seeing as the `_rootDestination` is a SharedFlow, it does
        // not retain its last emitted value. Therefore we need to just keep a reference to the
        // last emitted destination, so that we can perform the above logic ^^
        currentRootDest = newDestination
        _rootDestination.emit(newDestination)
    }

    private fun collectEvents() {
        launchScope {
            eventBus.getFilteredEvents<RootDestinationChange>().collect { event ->
                onRootDestinationChange(event.destination)
            }
        }
    }

    private fun loadData() {
        launchScope {
            passRepository.observeFolios().collect { folios ->
                onFoliosRetrieved(folios)
            }
        }
    }

    private suspend fun onFoliosRetrieved(folios: List<Folio>) {
        val parkIds = folios.map { it.homeParkId }.toList().distinct()
        val gamingPassCount = gamingRepository.observeReservations().first().count()
        /*
            This is a _really_ important if statement. parkRepository::getParksByIds under the hood
            will hit the parks API to get all parks, and this should _not_ happen until after the
            splash screen has retrieved an auth token. Otherwise we introduce a race condition
            on iOS to who will fetch and cache an auth token first. On first app launch we will
            not have any folios, so we wont have any parks to fetch here.
         */
        val parks =
            if (parkIds.isNotEmpty()) {
                parkRepository.getParksByIds(parkIds).result.orEmpty()
            } else {
                emptyList()
            }
        val navItems = uiMapper.mapFolios(folios, parks, gamingPassCount)
        updateState { state ->
            state.copy(
                drawerItems = navItems,
                privacyPolicyUrl = addTrackingParams(PRIVACY_POLICY_URL, qmSID, qmUID),
                termsOfUsePolicyUrl = addTrackingParams(TERMS_OF_USE_URL, qmSID, qmUID),
                feedbackUrl = addTrackingParams(FEEDBACK_URL, qmSID, qmUID),
            )
        }
    }

    private fun getSessionData() {
        qmSessionManager.getQMSession(
            onSuccess = {
                settingsDao.quantumMetricSID = it.sessionId
                settingsDao.quantumMetricUID = it.userId
            },
        )
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }

    companion object {
        const val KEY_SELECTED_PARK = "selectedPark"
        val PRIVACY_POLICY_URL = "https://www.sixflags.com/privacy-policy".sanitiseUrl()
        val TERMS_OF_USE_URL = "https://www.sixflags.com/terms-of-use".sanitiseUrl()
        val FEEDBACK_URL = "https://airtable.com/shr3wi4h9KNH5qxnV".sanitiseUrl()
    }
}
