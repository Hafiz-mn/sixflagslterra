package com.sixflags.kmp.gaming.presentation.signup

import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.extensions.ListItemsModifier
import com.sixflags.kmp.core.extensions.firstInstanceOf
import com.sixflags.kmp.core.extensions.firstInstanceOfOrNull
import com.sixflags.kmp.core.extensions.updateElementsWithType
import com.sixflags.kmp.core.extensions.updateWhere
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_ERROR_AGEREQUIREMENT_MESSAGE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_ERROR_AGEREQUIREMENT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_ERROR_REGISTER
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.Continue
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.FieldValueChanged
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ResetNavigationState
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.ToggleAcceptedSweepstakesTerms
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedGame
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupAction.UpdateSelectedPass
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.GameSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PassSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.AGE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.Companion.PARENT_INPUT_FIELDS
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.EMAIL
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.FIRST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.LAST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PHONE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation.SlotSelection
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupState
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.AT_THE_PARK
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.AWAY_FROM_PARK
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel.LOCATION_DISABLED
import com.sixflags.kmp.gaming.presentation.signup.model.PassUiModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.take

private const val MAX_AGE_PARENT_INFO_REQUIRED = 17

@ImmutableModel
class GamingSignupViewModel internal constructor(
    private val mapper: GamingUiMapper,
    private val passRepository: PassRepository,
    private val gamingRepository: GamingRepository,
    private val stringResolver: StringResolver,
    private val parkRepository: ParkRepository,
    private val locationHandler: LocationHandler,
    private val errorHandler: ErrorHandler,
) : SalientViewModel<GamingSignupState, GamingSignupAction>() {

    init {
        fetchData()
    }

    override fun initialState() = GamingSignupState.initState()

    override fun onViewAction(action: GamingSignupAction) {
        when (action) {
            is FieldValueChanged -> updateFormInputValue(action.id, action.value)
            is UpdateSelectedPass -> updateSelectedPass(action.pass)
            is UpdateSelectedGame -> updateSelectedGame(action.type)
            is ToggleAcceptedSweepstakesTerms -> toggleAcceptedSweepstakesTerms()
            is Continue -> validateFormAndContinue(isSweepstakesEntry = false)
            is ResetNavigationState -> resetNavigationState()
            /* EnterSweepstakes */
            else -> validateFormAndContinue(isSweepstakesEntry = true)
        }
    }

    private fun fetchData() {
        updateState { state -> state.copy(inProgress = true) }

        launchScope {
            combine(
                flow = parkRepository.observeSelectedPark().filterNotNull(),
                flow2 = passRepository.observeFolios().take(1),
                transform = { park, folios -> onDataRetrieved(park, folios) },
            ).collect()
        }
    }

    private suspend fun onDataRetrieved(park: Park, folios: List<Folio>) {
        val locationStatus = when {
            !locationHandler.hasLocationPermission() -> LOCATION_DISABLED
            locationHandler.isCloseToLocation(park.location) -> AT_THE_PARK
            else -> AWAY_FROM_PARK
        }

        updateState { state ->
            state.copy(
                inProgress = false,
                content = mapper.getSignupContent(folios, locationStatus),
                shouldDisableCTAs = locationStatus != AT_THE_PARK,
            )
        }
    }

    private fun updateSelectedPass(pass: PassUiModel) {
        updateState { state ->
            state.copy(
                content = state.content
                    .updateElementsWithType<GamingSignupContent, PassSelectionComponent> { component ->
                        component.copy(
                            passes = component.passes.map {
                                it.copy(isSelected = it.mediaNumber == pass.mediaNumber)
                            },
                        )
                    }
                    .updateElementsWithType<GamingSignupContent, PlayerDetailsComponent> { component ->
                        component.copy(
                            detailsForm = component.detailsForm.updateWhere(
                                ListItemsModifier(
                                    predicate = { it.id == FIRST_NAME },
                                    transform = { it.copy(value = pass.firstName, error = null) },
                                ),
                                ListItemsModifier(
                                    predicate = { it.id == LAST_NAME },
                                    transform = { it.copy(value = pass.lastName, error = null) },
                                ),
                            ),
                        )
                    },
            )
        }
    }

    private fun updateSelectedGame(gameType: GameTypeUiModel) {
        updateState { state ->
            state.copy(
                shouldDisplayContinueError = false,
                shouldDisplaySweepstakesError = false,
                content = state.content
                    .updateElementsWithType<GamingSignupContent, GameSelectionComponent> { comp ->
                        comp.copy(
                            isError = false,
                            games = comp.games.map {
                                it.copy(isSelected = it.type == gameType)
                            },
                        )
                    },
            )
        }
    }

    private fun updateFormInputValue(id: GamingSignupInputId, value: String) {
        updateState { state ->
            state.copy(
                shouldDisplayContinueError = false,
                shouldDisplaySweepstakesError = false,
                content = state.content
                    .updateElementsWithType<GamingSignupContent, SweepstakesComponent> {
                        when (id) {
                            FIRST_NAME, LAST_NAME, EMAIL, PHONE -> it.copy(
                                acceptedSweepstakesTerms = false,
                                hasEnteredSweepstakes = false,
                            )
                            else -> it
                        }
                    }
                    .updateElementsWithType<GamingSignupContent, PlayerDetailsComponent> { comp ->
                        comp.copy(
                            detailsForm = comp.detailsForm
                                .updateWhere(
                                    ListItemsModifier(
                                        predicate = { it.id == id },
                                        transform = { it.copy(value = value, error = null) },
                                    ),
                                    // update parent input fields validation rules based on player age
                                    ListItemsModifier(
                                        predicate = {
                                            id == AGE && PARENT_INPUT_FIELDS.contains(it.id)
                                        },
                                        transform = {
                                            val age = value.toIntOrNull() ?: 0
                                            val parentInfoRequired =
                                                age <= MAX_AGE_PARENT_INFO_REQUIRED
                                            it.copy(
                                                validationEnabled = parentInfoRequired,
                                                error = if (parentInfoRequired) it.error else null,
                                                label = if (it.id != AGE) {
                                                    it.label.adjustAsterix(parentInfoRequired)
                                                } else {
                                                    it.label
                                                },
                                            )
                                        },
                                    ),
                                ),
                        )
                    },
            )
        }
    }

    private fun String.adjustAsterix(isRequired: Boolean): String {
        return when {
            isRequired && this.endsWith("*") -> this
            isRequired -> "$this *"
            else -> this.removeSuffix("*").trim()
        }
    }

    private fun toggleAcceptedSweepstakesTerms() {
        updateState { state ->
            state.copy(
                content = state.content
                    .updateElementsWithType<GamingSignupContent, SweepstakesComponent> {
                        it.copy(acceptedSweepstakesTerms = !it.acceptedSweepstakesTerms)
                    },
            )
        }
    }

    /**
     * @param isSweepstakesEntry true when the user is submitting sweepstakes entry. False when user
     *                           user is continuing to next screen.
     */
    private fun validateFormAndContinue(isSweepstakesEntry: Boolean) {
        // validate form
        val validatedForm = getValidatedForm()

        val selectedGame = currentState.content.firstInstanceOf<GameSelectionComponent>()
            .games
            .firstOrNull { it.isSelected }

        val sweepstakesComponent = currentState.content
            .firstInstanceOfOrNull<SweepstakesComponent>()

        val signupRequest = mapper.getSignupRequest(
            detailsForm = validatedForm,
            isSweepstakesTermsAgreed = sweepstakesComponent?.acceptedSweepstakesTerms == true,
        )

        // Selected game must be set when user is submitting, but is not required when entering sweepstakes
        if (validatedForm.any { it.error != null } || (!isSweepstakesEntry && selectedGame == null)) {
            updateState { state ->
                state.copy(
                    content = state.content
                        .updateElementsWithType<GamingSignupContent, PlayerDetailsComponent> {
                            it.copy(detailsForm = validatedForm)
                        }.updateElementsWithType<GamingSignupContent, GameSelectionComponent> {
                            it.copy(isError = selectedGame == null && !isSweepstakesEntry)
                        },
                    shouldDisplayContinueError = !isSweepstakesEntry,
                    shouldDisplaySweepstakesError = isSweepstakesEntry,
                )
            }
        } else if (selectedGame != null && selectedGame.minAge > signupRequest.age) {
            displayMinAgeErrorDialog()
        } else if (isSweepstakesEntry) {
            signupToSweepstakes(signupRequest)
        } else {
            updateState { state ->
                state.copy(
                    shouldDisplayContinueError = false,
                    shouldDisplaySweepstakesError = false,
                    navigationState = SlotSelection(
                        firstName = signupRequest.firstName,
                        lastName = signupRequest.lastName,
                        age = signupRequest.age,
                        email = signupRequest.email,
                        phone = signupRequest.phone,
                        // Safe double bang as this is being validated in first if branch
                        stationType = selectedGame!!.type.id,
                    ),
                )
            }
        }
    }

    private fun getValidatedForm() = currentState.content.firstInstanceOf<PlayerDetailsComponent>()
        .detailsForm.map { it.copy(error = it.validate()) }

    private fun signupToSweepstakes(signupRequest: GamingSignupRequest) {
        updateState { state ->
            state.copy(
                registrationInProgress = true,
                shouldDisplayContinueError = false,
                shouldDisplaySweepstakesError = false,
                content = state.content.updateElementsWithType<GamingSignupContent, SweepstakesComponent> {
                    it.copy(error = null)
                },
            )
        }

        launchScope {
            val (result, error) = gamingRepository.register(signupRequest)
            updateState { state ->
                state.copy(
                    registrationInProgress = false,
                    content = state.content.updateElementsWithType<GamingSignupContent, SweepstakesComponent> {
                        it.copy(
                            hasEnteredSweepstakes = result != null,
                            error = error?.let { stringResolver.resolve(GAMING_ERROR_REGISTER) },
                        )
                    },
                )
            }
        }
    }

    private fun displayMinAgeErrorDialog() {
        updateState { state ->
            state.copy(
                shouldDisplayContinueError = false,
                shouldDisplaySweepstakesError = false,
                dialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(GAMING_ERROR_AGEREQUIREMENT_TITLE),
                    message = stringResolver.resolve(GAMING_ERROR_AGEREQUIREMENT_MESSAGE),
                    primaryAction = { dismissDialog() },
                    secondaryAction = {},
                ),
            )
        }
    }

    private fun dismissDialog() {
        updateState { state ->
            state.copy(dialogState = DialogState.None)
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(navigationState = GamingSignupNavigation.None)
        }
    }

    companion object {
        const val GAMING_RULES_URL = "https://www.sixflags.com/gameon?noheaders"
    }
}
