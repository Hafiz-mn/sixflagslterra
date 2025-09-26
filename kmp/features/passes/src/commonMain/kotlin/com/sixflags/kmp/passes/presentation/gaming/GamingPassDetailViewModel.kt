package com.sixflags.kmp.passes.presentation.gaming

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.gaming.GamingReservationUiMapper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.gaming.model.GamingPassDetailAction
import com.sixflags.kmp.passes.presentation.gaming.model.GamingPassDetailState

class GamingPassDetailViewModel internal constructor(
    private val args: Args,
    private val gamingRepository: GamingRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: GamingReservationUiMapper,
) : SalientViewModel<GamingPassDetailState, GamingPassDetailAction>() {

    data class Args(
        val id: Long,
    )

    init {
        loadData()
    }

    override fun initialState(): GamingPassDetailState = GamingPassDetailState.initState()

    override fun onViewAction(action: GamingPassDetailAction) {
        when (action) {
            /* CancelPass */
            else -> cancelPass()
        }
    }

    private fun loadData() {
        updateState { state ->
            state.copy(
                inProgress = true,
                error = SnackState.None,
            )
        }
        launchScope {
            gamingRepository.getReservation(args.id)
                .onSuccess(::onReservationRetrieved)
                .onError(::onLoadDataFail)
        }
    }

    private fun onReservationRetrieved(reservation: GamingReservation) {
        updateState { state ->
            state.copy(
                inProgress = false,
                passHolderName = reservation.player.fullName,
                reservationInfo = uiMapper.mapInfo(reservation),
            )
        }
    }

    private fun cancelPass() {
        updateState { state ->
            state.copy(
                inProgress = true,
                error = SnackState.None,
            )
        }
        launchScope {
            gamingRepository.cancelReservation(args.id)
                .onSuccess { onCancelPassSuccess() }
                .onError(::onCancelPassFail)
        }
    }

    private fun onCancelPassSuccess() {
        updateState { state -> state.copy(shouldNavigateBack = true) }
    }

    private fun onLoadDataFail(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = SnackState.AlertWithAction(
                    message = errorHandler.getErrorMessage(error),
                    action = { loadData() },
                ),
            )
        }
    }

    private fun onCancelPassFail(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = SnackState.AlertWithAction(
                    message = errorHandler.getErrorMessage(error),
                    action = { cancelPass() },
                ),
            )
        }
    }
}
