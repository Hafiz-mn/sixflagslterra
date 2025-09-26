package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.PlayerInfo
import com.sixflags.kmp.core.domain.gaming.model.ReservationConfirmation
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.test.FakeRepository
import com.soywiz.klock.DateTime
import kotlinx.coroutines.flow.Flow

class FakeGamingRepository(
    override var isError: Boolean,
    var isEmpty: Boolean,
    var errorResponse: RepositoryError = RepositoryError.Generic(IllegalStateException()),
) : FakeRepository, GamingRepository {
    override fun observeReservations(): Flow<List<GamingReservation>> {
        return flowResult { if (isEmpty) emptyList() else fakeGamingReservations }
    }

    override fun observeUpcomingReservations(): Flow<List<GamingReservation>> {
        return flowResult { if (isEmpty) emptyList() else fakeGamingReservations }
    }

    override suspend fun getReservation(id: Long): RepositoryResult<GamingReservation> {
        return repositoryResult { fakeGamingReservations.first { it.id == id } }
    }

    override suspend fun getAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): RepositoryResult<List<TimeSlot>> {
        return repositoryResult(error = errorResponse) { fakeTimeSlots }
    }

    override suspend fun register(request: GamingSignupRequest): RepositoryResult<Unit> {
        return repositoryResult(error = errorResponse) { }
    }

    override suspend fun reserveTimeSlot(request: GamingReserveTimeRequest): RepositoryResult<ReservationConfirmation> {
        return repositoryResult(error = errorResponse) { fakeReservationConfirmation }
    }

    override suspend fun cancelReservation(id: Long): RepositoryResult<Unit> {
        return repositoryResult { }
    }

    companion object {
        val fakeTimeSlots = listOf(
            TimeSlot(
                id = 1,
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 8, minute = 30),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 8, minute = 45),
                stationType = 1,
                slotsAvailable = 5,
            ),
            TimeSlot(
                id = 2,
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 8, minute = 50),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 0, minute = 5),
                stationType = 1,
                slotsAvailable = 6,
            ),
            TimeSlot(
                id = 3,
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 10),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 25),
                stationType = 1,
                slotsAvailable = 1,
            ),
            TimeSlot(
                id = 4,
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 30),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 45),
                stationType = 1,
                slotsAvailable = 0,
            ),
        )

        val fakeReservationConfirmation = ReservationConfirmation(
            id = 1,
            blockId = 1478,
            startTime = DateTime(year = 2023, month = 6, day = 14, hour = 17, minute = 50),
            endTime = DateTime(year = 2023, month = 6, day = 14, hour = 18, minute = 5),
            stationType = 1,
            gamerHouseId = 6,
            gamerHouseName = "SFMM Gamer House",
            parkId = 6,
        )

        val fakeGamingReservations = listOf(
            GamingReservation(
                id = 1,
                player = PlayerInfo(
                    firstName = "John",
                    lastName = "Doe",
                    email = "john@mail.com",
                    phone = "",
                    age = 18,
                ),
                startTime = DateTime(year = 2023, month = 1, day = 6, hour = 9, minute = 30),
                endTime = DateTime(year = 2023, month = 1, day = 6, hour = 9, minute = 45),
                stationType = 1,
                location = "Near Kingda Ka",
            ),
            GamingReservation(
                id = 2,
                player = PlayerInfo(
                    firstName = "John",
                    lastName = "Doe",
                    email = "john@mail.com",
                    phone = "",
                    age = 18,
                ),
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 30),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 45),
                stationType = 2,
                location = null,
            ),
            GamingReservation(
                id = 3,
                player = PlayerInfo(
                    firstName = "John",
                    lastName = "Doe",
                    email = "john@mail.com",
                    phone = "",
                    age = 18,
                ),
                startTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 30),
                endTime = DateTime(year = 2023, month = 6, day = 13, hour = 9, minute = 45),
                stationType = 3,
                location = null,
            ),
        )
    }
}
