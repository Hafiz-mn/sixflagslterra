package com.sixflags.kmp.gaming.presentation.schedule

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.RepositoryError.Server
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.PlayerInfo
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.extensions.updateWhere
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_BOOKING_ERROR_SLOTNOTAVAILABLE_MESSAGE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_BOOKING_ERROR_SLOTNOTAVAILABLE_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_BOOKING_HEADER_ERROR
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_TIMESLOT_SUBTITLE_PLURAL
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.gaming.presentation.GamingUiMapper
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.BookSelectedTimeSlot
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.Retry
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionAction.UpdateSelectedTimeSlot
import com.sixflags.kmp.gaming.presentation.schedule.model.TimeSlotSelectionState
import io.ktor.http.HttpStatusCode.Companion.NotAcceptable
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class TimeSlotSelectionViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val gamingRepository: GamingRepository,
    private val uiMapper: GamingUiMapper,
    private val stringResolver: StringResolver,
    private val errorHandler: ErrorHandler,
) : SalientViewModel<TimeSlotSelectionState, TimeSlotSelectionAction>() {

    override fun initialState() = TimeSlotSelectionState.initState()

    data class Args(
        val firstName: String,
        val lastName: String,
        val age: Int,
        val email: String,
        val phone: String,
        val stationType: Int,
    )

    init {
        fetchData()
    }

    override fun onViewAction(action: TimeSlotSelectionAction) {
        when (action) {
            is UpdateSelectedTimeSlot -> updateSelectedTimeSlot(action.timeSlotId)
            is Retry -> fetchData()
            is BookSelectedTimeSlot -> bookSelectedTimeSlot()
        }
    }

    private fun fetchData() {
        updateState { state -> state.copy(inProgress = true, errorMessage = null) }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                gamingRepository.getAvailableScheduleBlocks(
                    parkId = park.id,
                    stationType = args.stationType,
                )
                    .onSuccess { onScheduleRetrieved(park, timeSlots = it) }
                    .onError(::handleError)
            }
        }
    }

    private fun updateSelectedTimeSlot(timeSlotId: Int) {
        updateState { state ->
            state.copy(
                timeSlots = state.timeSlots.map {
                    it.copy(isSelected = it.id == timeSlotId)
                },
            )
        }
    }

    private fun bookSelectedTimeSlot() {
        updateState { state -> state.copy(bookingInProgress = true) }

        launchScope {
            gamingRepository.reserveTimeSlot(
                GamingReserveTimeRequest(
                    player = PlayerInfo(
                        firstName = args.firstName,
                        lastName = args.lastName,
                        age = args.age,
                        email = args.email,
                        phone = args.phone,
                    ),
                    parkId = currentState.parkId,
                    stationType = args.stationType,
                    timeslot = currentState.selectedTimeSlot!!.startTime,
                ),
            ).onSuccess {
                updateState { state ->
                    state.copy(
                        bookingInProgress = false,
                        bookingId = it.id,
                    )
                }
            }.onError(::handleBookingError)
        }
    }

    private fun onScheduleRetrieved(park: Park, timeSlots: List<TimeSlot>) {
        updateState { state ->
            state.copy(
                inProgress = false,
                parkId = park.id,
                timeSlots = timeSlots.map(uiMapper::mapTimeSlot),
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

    private fun handleBookingError(error: RepositoryError) {
        if (error is Server && error.responseCode == NotAcceptable.value) {
            displayBookingErrorDialog(
                title = stringResolver
                    .resolve(GAMING_TIMESLOT_BOOKING_ERROR_SLOTNOTAVAILABLE_TITLE),
                message = stringResolver
                    .resolve(GAMING_TIMESLOT_BOOKING_ERROR_SLOTNOTAVAILABLE_MESSAGE),
                clearSelectedSlot = true,
            )
        } else {
            displayBookingErrorDialog(
                title = stringResolver.resolve(GAMING_TIMESLOT_BOOKING_HEADER_ERROR),
                message = errorHandler.getErrorMessage(error),
                clearSelectedSlot = false,
            )
        }
    }

    private fun displayBookingErrorDialog(
        title: String,
        message: String,
        clearSelectedSlot: Boolean,
    ) {
        updateState { state ->
            state.copy(
                bookingInProgress = false,
                timeSlots = state.timeSlots.updateWhere(
                    predicate = { clearSelectedSlot && it.isSelected },
                    transform = {
                        it.copy(
                            isSelected = false,
                            subtitle = stringResolver
                                .resolve(GAMING_TIMESLOT_SUBTITLE_PLURAL, arrayOf("0")),
                            hasSlots = false,
                        )
                    },
                ),
                dialogState = DialogState.MessageWithActions(
                    title = title,
                    message = message,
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
}
