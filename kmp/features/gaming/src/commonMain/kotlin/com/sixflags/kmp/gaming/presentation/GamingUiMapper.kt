package com.sixflags.kmp.gaming.presentation

import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_FIELDREQUIRED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_INVALIDEMAIL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_INVALIDPHONENUMBER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_EVENT_DATE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_EVENT_LOCATION
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_AGE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_EMAILADDRESS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_FIRSTNAME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_LASTNAME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_PARENTEMAILADDRESS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_PARENTFIRSTNAME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_PARENTLASTNAME
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_PARENTPHONENUMBER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_FORMINPUT_PHONENUMBER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAMESELECTION_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_FIFA
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_FORTNITE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_LEAGUEOFLEGENDS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_PASSSELECTION_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_PLAYERDETAILS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_SIGNUP_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_STATION_CONSOLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_STATION_PC
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_SWEEPSTAKES_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_SUBTITLE_PLURAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_SUBTITLE_SINGULAR
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.InputType
import com.sixflags.kmp.core.ui.model.emailValidator
import com.sixflags.kmp.core.ui.model.notEmptyValidator
import com.sixflags.kmp.core.ui.model.phoneValidator
import com.sixflags.kmp.core.ui.model.plus
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.FIFA
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.FORTNITE
import com.sixflags.kmp.gaming.presentation.signup.model.GameTypeUiModel.LEAGUE_OF_LEGENDS
import com.sixflags.kmp.gaming.presentation.signup.model.GameUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.GameSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.HeaderComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PassSelectionComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.SweepstakesComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.AGE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.EMAIL
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.FIRST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.LAST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_EMAIL
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_FIRST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_LAST_NAME
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PARENT_PHONE
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId.PHONE
import com.sixflags.kmp.gaming.presentation.signup.model.LocationStatusUiModel
import com.sixflags.kmp.gaming.presentation.signup.model.PassUiModel
import com.soywiz.klock.Date

private const val MIN_GAME_AGE = 13
private val SWEEPSTAKES_END_DATE = Date(year = 2023, month = 8, day = 5)

internal class GamingUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
) {

    fun mapTimeSlot(timeSlot: TimeSlot): TimeSlotUiModel {
        return TimeSlotUiModel(
            id = timeSlot.id,
            startTime = timeSlot.startTime.format(API_DATE_TIME),
            title = stringResolver.resolve(
                DATE_RANGE_CONTENT,
                arrayOf(
                    timeSlot.startTime.format(localeProvider.getDisplayTimeFormat()),
                    timeSlot.endTime.format(localeProvider.getDisplayTimeFormat()),
                ),
            ),
            subtitle = stringResolver.resolve(
                if (timeSlot.slotsAvailable == 1) {
                    GAMING_TIMESLOT_SUBTITLE_SINGULAR
                } else {
                    GAMING_TIMESLOT_SUBTITLE_PLURAL
                },
                arrayOf(timeSlot.slotsAvailable.toString()),
            ),
            hasSlots = timeSlot.slotsAvailable != 0,
            isSelected = false,
        )
    }

    fun getSignupContent(
        passes: List<Folio>,
        locationStatus: LocationStatusUiModel,
    ): List<GamingSignupContent> {
        return buildList {
            add(getSignupHeaderComponent(locationStatus))
            if (passes.isNotEmpty()) {
                add(getSignupPassSelectionComponent(passes))
            }
            add(getSignupPlayerDetailsComponent())
            if (dateTimeProvider.now().date < SWEEPSTAKES_END_DATE) {
                add(getSignupSweepstakesComponent())
            }
            add(getSignupGameSelectionComponent())
        }
    }

    fun getSignupRequest(
        detailsForm: List<FormInput<GamingSignupInputId>>,
        isSweepstakesTermsAgreed: Boolean,
    ): GamingSignupRequest {
        val inputValues = detailsForm.associateBy(
            keySelector = { it.id },
            valueTransform = { it.value },
        )

        return GamingSignupRequest(
            firstName = inputValues.getValue(FIRST_NAME),
            lastName = inputValues.getValue(LAST_NAME),
            email = inputValues.getValue(EMAIL),
            phone = inputValues.getValue(PHONE),
            age = inputValues.getValue(AGE).toIntOrNull() ?: 0,
            parentFirstName = inputValues.getValue(PARENT_FIRST_NAME),
            parentLastName = inputValues.getValue(PARENT_LAST_NAME),
            parentEmail = inputValues.getValue(PARENT_EMAIL),
            parentPhone = inputValues.getValue(PARENT_PHONE),
            isSweepstakesTermsAgreed = isSweepstakesTermsAgreed,
        )
    }

    private fun getSignupHeaderComponent(locationStatus: LocationStatusUiModel): HeaderComponent {
        return HeaderComponent(
            title = stringResolver.resolve(GAMING_SIGNUP_TITLE),
            date = stringResolver.resolve(GAMING_EVENT_DATE),
            location = stringResolver.resolve(GAMING_EVENT_LOCATION),
            locationStatus = locationStatus,
        )
    }

    private fun getSignupPlayerDetailsComponent(): PlayerDetailsComponent {
        return PlayerDetailsComponent(
            title = stringResolver.resolve(GAMING_PLAYERDETAILS_TITLE),
            detailsForm = getSignupPlayerInputFields() + getSignupParentInputFields(),
        )
    }

    private fun getSignupPlayerInputFields(): List<FormInput<GamingSignupInputId>> {
        val notEmptyValidator = notEmptyValidator(
            error = stringResolver.resolve(ERROR_DEFAULT_FIELDREQUIRED),
        )

        return listOf(
            FormInput(
                id = FIRST_NAME,
                inputType = InputType.NAME,
                label = stringResolver.resolve(GAMING_FORMINPUT_FIRSTNAME),
                validator = notEmptyValidator,
            ),
            FormInput(
                id = LAST_NAME,
                inputType = InputType.NAME,
                label = stringResolver.resolve(GAMING_FORMINPUT_LASTNAME),
                validator = notEmptyValidator,
            ),
            FormInput(
                id = AGE,
                inputType = InputType.NUMBER,
                label = stringResolver.resolve(GAMING_FORMINPUT_AGE),
                validator = notEmptyValidator,
            ),
            FormInput(
                id = EMAIL,
                inputType = InputType.EMAIL,
                label = stringResolver.resolve(GAMING_FORMINPUT_EMAILADDRESS),
                validator = notEmptyValidator + emailValidator(
                    error = stringResolver.resolve(ERROR_DEFAULT_INVALIDEMAIL),
                ),
            ),
            FormInput(
                id = PHONE,
                inputType = InputType.PHONE,
                label = stringResolver.resolve(GAMING_FORMINPUT_PHONENUMBER),
                validator = notEmptyValidator + phoneValidator(
                    error = stringResolver.resolve(ERROR_DEFAULT_INVALIDPHONENUMBER),
                ),
            ),
        )
    }

    private fun getSignupParentInputFields(): List<FormInput<GamingSignupInputId>> {
        val notEmptyValidator = notEmptyValidator(
            error = stringResolver.resolve(ERROR_DEFAULT_FIELDREQUIRED),
        )

        return listOf(
            FormInput(
                id = PARENT_EMAIL,
                inputType = InputType.EMAIL,
                label = stringResolver.resolve(GAMING_FORMINPUT_PARENTEMAILADDRESS),
                validationEnabled = false,
                validator = notEmptyValidator + emailValidator(
                    error = stringResolver.resolve(ERROR_DEFAULT_INVALIDEMAIL),
                ),
            ),
            FormInput(
                id = PARENT_PHONE,
                inputType = InputType.PHONE,
                label = stringResolver.resolve(GAMING_FORMINPUT_PARENTPHONENUMBER),
                validationEnabled = false,
                validator = notEmptyValidator + phoneValidator(
                    error = stringResolver.resolve(ERROR_DEFAULT_INVALIDPHONENUMBER),
                ),
            ),
            FormInput(
                id = PARENT_FIRST_NAME,
                inputType = InputType.NAME,
                validationEnabled = false,
                label = stringResolver.resolve(GAMING_FORMINPUT_PARENTFIRSTNAME),
                validator = notEmptyValidator,
            ),
            FormInput(
                id = PARENT_LAST_NAME,
                inputType = InputType.NAME,
                validationEnabled = false,
                label = stringResolver.resolve(GAMING_FORMINPUT_PARENTLASTNAME),
                validator = notEmptyValidator,
            ),
        )
    }

    private fun getSignupPassSelectionComponent(passes: List<Folio>): PassSelectionComponent {
        return PassSelectionComponent(
            title = stringResolver.resolve(GAMING_PASSSELECTION_TITLE),
            passes = passes.map {
                PassUiModel(
                    mediaNumber = "#${it.mediaNumber}",
                    firstName = it.firstName,
                    lastName = it.lastName,
                    isSelected = false,
                )
            },
        )
    }

    private fun getSignupGameSelectionComponent(): GameSelectionComponent {
        return GameSelectionComponent(
            title = stringResolver.resolve(GAMING_GAMESELECTION_TITLE),
            isError = false,
            games = listOf(
                GameUiModel(
                    type = LEAGUE_OF_LEGENDS,
                    name = stringResolver.resolve(GAMING_GAME_LEAGUEOFLEGENDS),
                    station = stringResolver.resolve(GAMING_STATION_PC),
                    minAge = MIN_GAME_AGE,
                    isSelected = false,
                ),
                GameUiModel(
                    type = FORTNITE,
                    name = stringResolver.resolve(GAMING_GAME_FORTNITE),
                    station = stringResolver.resolve(GAMING_STATION_PC),
                    minAge = MIN_GAME_AGE,
                    isSelected = false,
                ),
                GameUiModel(
                    type = FIFA,
                    name = stringResolver.resolve(GAMING_GAME_FIFA),
                    station = stringResolver.resolve(GAMING_STATION_CONSOLE),
                    minAge = MIN_GAME_AGE,
                    isSelected = false,
                ),
            ),
        )
    }

    private fun getSignupSweepstakesComponent(): SweepstakesComponent {
        return SweepstakesComponent(
            title = stringResolver.resolve(GAMING_SWEEPSTAKES_TITLE),
            hasEnteredSweepstakes = false,
            acceptedSweepstakesTerms = false,
            error = null,
        )
    }
}
