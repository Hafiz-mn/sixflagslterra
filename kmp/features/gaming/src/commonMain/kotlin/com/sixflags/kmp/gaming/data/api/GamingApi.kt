package com.sixflags.kmp.gaming.data.api

import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_PARK_ID
import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_STATION_TYPE
import com.sixflags.kmp.core.api.data.api.core.Endpoints.GAMING_AVAILABLE_SCHEDULE
import com.sixflags.kmp.core.api.data.api.core.Endpoints.GAMING_RESERVATION
import com.sixflags.kmp.core.api.data.api.core.Endpoints.GAMING_SIGNUP
import com.sixflags.kmp.core.api.data.api.core.Endpoints.cancelGamingSlot
import com.sixflags.kmp.core.api.data.api.core.Endpoints.reservationsByDeviceId
import com.sixflags.kmp.core.api.data.api.core.delete
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.executeCompletable
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.post
import com.sixflags.kmp.gaming.data.api.model.GamingReserveTimeRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.GamingSignupRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationConfirmationApiModel
import com.sixflags.kmp.gaming.data.api.model.TimeSlotsApiModel
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface GamingApi {

    suspend fun fetchReservations(deviceId: String): ApiResult<List<ReservationApiModel>>

    suspend fun fetchAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): ApiResult<TimeSlotsApiModel>

    suspend fun register(request: GamingSignupRequestApiModel): ApiResult<Unit>

    suspend fun reserveTimeSlot(request: GamingReserveTimeRequestApiModel): ApiResult<ReservationConfirmationApiModel>

    suspend fun cancelReservation(id: Long): ApiResult<Unit>
}

internal class DefaultGamingApi(
    private val client: HttpClient,
    private val json: Json,
) : GamingApi {
    override suspend fun fetchReservations(deviceId: String): ApiResult<List<ReservationApiModel>> {
        return client.execute {
            get(endpoint = reservationsByDeviceId(deviceId))
        }
    }

    override suspend fun fetchAvailableScheduleBlocks(
        parkId: Int,
        stationType: Int,
    ): ApiResult<TimeSlotsApiModel> {
        return client.execute {
            get(
                endpoint = GAMING_AVAILABLE_SCHEDULE,
                queryParams = mapOf(
                    PARAM_PARK_ID to parkId,
                    PARAM_STATION_TYPE to stationType,
                ),
            )
        }
    }

    override suspend fun register(request: GamingSignupRequestApiModel): ApiResult<Unit> {
        return client.executeCompletable {
            post(
                endpoint = GAMING_SIGNUP,
                jsonBody = json.encodeToString(request),
            )
        }
    }

    override suspend fun reserveTimeSlot(request: GamingReserveTimeRequestApiModel): ApiResult<ReservationConfirmationApiModel> {
        return client.execute {
            post(
                endpoint = GAMING_RESERVATION,
                jsonBody = json.encodeToString(request),
            )
        }
    }

    override suspend fun cancelReservation(id: Long): ApiResult<Unit> {
        return client.execute {
            delete(endpoint = cancelGamingSlot(id))
        }
    }
}
