package com.sixflags.kmp.gaming.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.core.model.onSuccess
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.error
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.db.dao.GamingReservationDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.ReservationConfirmation
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.gaming.data.api.GamingApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.minutes

private const val UPCOMING_RESERVATIONS_WITHIN = 15 // minutes
private const val REFRESH_RESERVATIONS_EVERY = 1 // minutes

internal class RemoteGamingRepository(
    private val gamingApi: GamingApi,
    private val gamingReservationDao: GamingReservationDao,
    private val settingsDao: SettingsDao,
    private val mapper: GamingRepositoryMapper,
    private val dispatcherProvider: DispatcherProvider,
    private val dateTimeProvider: DateTimeProvider,
    private val scope: CoroutineScope,
) : GamingRepository {

    override fun observeReservations(): Flow<List<GamingReservation>> {
        return gamingReservationDao.observeAllReservations()
            // Refresh data from api
            .onStart { refreshReservations() }
            .map { it.map(mapper::mapDbReservation) }
            .map { reservations -> reservations.filter { it.endTime >= dateTimeProvider.now() } }
            .flowOn(dispatcherProvider.io())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUpcomingReservations(): Flow<List<GamingReservation>> {
        return observeReservations()
            .transformLatest { reservations ->
                if (reservations.isEmpty()) {
                    emit(emptyList())
                } else {
                    while (true) {
                        val upcomingReservations = reservations.filter {
                            val minutesUntil = (it.startTime - dateTimeProvider.now()).minutes.toInt()
                            minutesUntil <= UPCOMING_RESERVATIONS_WITHIN && it.endTime > dateTimeProvider.now()
                        }.sortedBy { it.startTime }

                        emit(upcomingReservations)

                        // refresh the list periodically
                        delay(REFRESH_RESERVATIONS_EVERY.minutes)
                    }
                }
            }
    }

    override suspend fun getReservation(id: Long): RepositoryResult<GamingReservation> {
        val reservation = withContext(dispatcherProvider.io()) {
            gamingReservationDao.getReservationById(id)
        }

        return if (reservation != null) {
            success(mapper.mapDbReservation(reservation))
        } else {
            error(
                RepositoryError.Generic(
                    IllegalArgumentException("Reservation with id: $id not found"),
                ),
            )
        }
    }

    override suspend fun getAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): RepositoryResult<List<TimeSlot>> {
        return withContext(dispatcherProvider.io()) {
            gamingApi.fetchAvailableScheduleBlocks(parkId, stationType)
                .asRepositoryResult()
                .flatMap { results -> results.timeSlots.map(mapper::mapTimeSlot) }
        }
    }

    override suspend fun register(request: GamingSignupRequest): RepositoryResult<Unit> {
        return withContext(dispatcherProvider.io()) {
            gamingApi.register(mapper.mapSignupRequest(request))
                .asRepositoryResult()
        }
    }

    override suspend fun reserveTimeSlot(
        request: GamingReserveTimeRequest,
    ): RepositoryResult<ReservationConfirmation> {
        val deviceId = settingsDao.deviceId
        return if (deviceId != null) {
            withContext(dispatcherProvider.io()) {
                gamingApi.reserveTimeSlot(
                    mapper.mapReserveRequest(
                        deviceId = deviceId,
                        request = request,
                    ),
                ).asRepositoryResult()
                    .flatMap(mapper::mapReservationConfirmation)
                    .onSuccess { confirmation ->
                        gamingReservationDao.addReservation(
                            mapper.mapReservationConfirmationToReservationDbModel(
                                confirmation = confirmation,
                                player = request.player,
                            ),
                        )
                    }
            }
        } else {
            error(RepositoryError.Generic(IllegalStateException("No device id found")))
        }
    }

    override suspend fun cancelReservation(id: Long): RepositoryResult<Unit> {
        return gamingApi.cancelReservation(id)
            // Only remove the persisted model if the API succeeds
            .onSuccess { gamingReservationDao.removeReservation(id) }
            .asRepositoryResult().flatMap {}
    }

    private fun refreshReservations() {
        scope.launch {
            settingsDao.deviceId?.let { deviceId ->
                withContext(dispatcherProvider.io()) {
                    gamingApi.fetchReservations(deviceId).onSuccess { reservations ->
                        gamingReservationDao.replaceAllReservations(
                            reservations.map(mapper::mapReservationToDbModel),
                        )
                    }
                }
            }
        }
    }
}
