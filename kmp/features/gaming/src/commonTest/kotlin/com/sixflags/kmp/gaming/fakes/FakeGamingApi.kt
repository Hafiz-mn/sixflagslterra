package com.sixflags.kmp.gaming.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.gaming.data.api.GamingApi
import com.sixflags.kmp.gaming.data.api.model.GamingReserveTimeRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.GamingSignupRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.PlayerInfoApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationBlockApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationConfirmationApiModel
import com.sixflags.kmp.gaming.data.api.model.TimeSlotApiModel
import com.sixflags.kmp.gaming.data.api.model.TimeSlotsApiModel

internal class FakeGamingApi(
    override val isError: Boolean,
) : FakeApi, GamingApi {

    override suspend fun fetchReservations(deviceId: String): ApiResult<List<ReservationApiModel>> {
        return apiResult { fakeReservations }
    }

    override suspend fun fetchAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): ApiResult<TimeSlotsApiModel> {
        return apiResult { TimeSlotsApiModel(fakeTimeSlots) }
    }

    override suspend fun register(request: GamingSignupRequestApiModel): ApiResult<Unit> {
        return apiResult { }
    }

    override suspend fun reserveTimeSlot(
        request: GamingReserveTimeRequestApiModel,
    ): ApiResult<ReservationConfirmationApiModel> {
        return apiResult { fakeReservationConfirmation }
    }

    override suspend fun cancelReservation(id: Long): ApiResult<Unit> {
        return apiResult { }
    }

    companion object {
        val fakeTimeSlots = listOf(
            TimeSlotApiModel(
                id = 1,
                startTime = "2023-06-13T08:30:00",
                endTime = "2023-06-13T08:45:00",
                stationType = 1,
                numberAvailable = 5,
            ),
            TimeSlotApiModel(
                id = 2,
                startTime = "2023-06-13T08:50:00",
                endTime = "2023-06-13T09:05:00",
                stationType = 1,
                numberAvailable = 6,
            ),
            TimeSlotApiModel(
                id = 3,
                startTime = "2023-06-13T09:10:00",
                endTime = "2023-06-13T09:25:00",
                stationType = 1,
                numberAvailable = 2,
            ),
            TimeSlotApiModel(
                id = 4,
                startTime = "2023-06-13T09:30:00",
                endTime = "2023-06-13T09:45:00",
                stationType = 1,
                numberAvailable = 0,
            ),
        )

        val fakeReservationConfirmation = ReservationConfirmationApiModel(
            id = 1,
            blockId = 1478,
            startTime = "2023-06-14T17:50:00",
            endTime = "2023-06-14T18:05:00",
            stationType = 1,
            gamerHouseId = 6,
            locationName = "SFMM Gamer House",
            parkId = 6,
        )

        val fakeReservations = listOf(
            ReservationApiModel(
                id = 1L,
                player = PlayerInfoApiModel(
                    deviceId = "",
                    firstName = "John",
                    lastName = "Doe",
                    email = "john@mail.com",
                    phone = "",
                    age = 18,
                    mediaNumber = "",
                ),
                block = ReservationBlockApiModel(
                    startTime = "2023-06-14T17:50:00",
                    endTime = "2023-06-14T18:05:00",
                    stationType = 1,
                ),
            ),
        )
    }
}
