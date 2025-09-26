package com.sixflags.kmp.core.domain.gaming

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.ReservationConfirmation
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import kotlinx.coroutines.flow.Flow

interface GamingRepository {
    fun observeReservations(): Flow<List<GamingReservation>>

    fun observeUpcomingReservations(): Flow<List<GamingReservation>>

    suspend fun getReservation(id: Long): RepositoryResult<GamingReservation>

    suspend fun getAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): RepositoryResult<List<TimeSlot>>

    suspend fun register(request: GamingSignupRequest): RepositoryResult<Unit>

    suspend fun reserveTimeSlot(request: GamingReserveTimeRequest): RepositoryResult<ReservationConfirmation>

    suspend fun cancelReservation(id: Long): RepositoryResult<Unit>
}
