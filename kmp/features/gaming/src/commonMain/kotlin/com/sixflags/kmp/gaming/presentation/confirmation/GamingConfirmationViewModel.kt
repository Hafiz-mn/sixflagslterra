package com.sixflags.kmp.gaming.presentation.confirmation

import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.gaming.GamingReservationUiMapper
import com.sixflags.kmp.core.utils.GamingReservationHandler
import com.sixflags.kmp.gaming.presentation.confirmation.model.GamingConfirmationAction
import com.sixflags.kmp.gaming.presentation.confirmation.model.GamingConfirmationState

@ImmutableModel
class GamingConfirmationViewModel internal constructor(
    private val args: Args,
    private val uiMapper: GamingReservationUiMapper,
    private val gamingRepository: GamingRepository,
    private val gamingReservationHandler: GamingReservationHandler,
) : SalientViewModel<GamingConfirmationState, GamingConfirmationAction>() {

    data class Args(
        val id: Long,
    )

    init {
        loadData(args)
    }

    override fun initialState(): GamingConfirmationState = GamingConfirmationState.initState()

    override fun onViewAction(action: GamingConfirmationAction) {
        launchScope {
            gamingReservationHandler.postSelectedReservationId(args.id)
        }
    }

    private fun loadData(args: Args) {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }

        launchScope {
            gamingRepository.getReservation(args.id)
                .onSuccess { reservation -> onReservationRetrieved(reservation) }
        }
    }

    private suspend fun onReservationRetrieved(reservation: GamingReservation) {
        // Post the ID to the gaming handler so that when we navigate to my passes, the
        // carousel on that screen will auto scroll to the ticket.
        gamingReservationHandler.postSelectedReservationId(reservation.id)
        updateState { state ->
            state.copy(
                inProgress = false,
                reservationInfo = uiMapper.mapInfo(reservation),
                reservationId = reservation.id,
            )
        }
    }
}
