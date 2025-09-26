package com.sixflags.kmp.gaming.domain

import com.sixflags.kmp.core.db.GamingReservationDbModel
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.gaming.model.GamingReserveTimeRequest
import com.sixflags.kmp.core.domain.gaming.model.GamingSignupRequest
import com.sixflags.kmp.core.domain.gaming.model.PlayerInfo
import com.sixflags.kmp.core.domain.gaming.model.ReservationConfirmation
import com.sixflags.kmp.core.domain.gaming.model.TimeSlot
import com.sixflags.kmp.core.utils.DateTimeUtils.API_DATE_TIME
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.gaming.data.api.model.GamingReserveTimeRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.GamingSignupRequestApiModel
import com.sixflags.kmp.gaming.data.api.model.PlayerInfoApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationApiModel
import com.sixflags.kmp.gaming.data.api.model.ReservationConfirmationApiModel
import com.sixflags.kmp.gaming.data.api.model.TimeSlotApiModel

internal class GamingRepositoryMapper {

    fun mapTimeSlot(timeSlot: TimeSlotApiModel) = TimeSlot(
        id = timeSlot.id,
        startTime = timeSlot.startTime.parseDateTime(),
        endTime = timeSlot.endTime.parseDateTime(),
        stationType = timeSlot.stationType,
        slotsAvailable = timeSlot.numberAvailable,
    )

    fun mapSignupRequest(request: GamingSignupRequest) = GamingSignupRequestApiModel(
        firstName = request.firstName,
        lastName = request.lastName,
        phone = request.phone,
        email = request.email,
        age = request.age,
        parentFirstName = request.parentFirstName,
        parentLastName = request.parentLastName,
        parentEmail = request.parentEmail,
        parentPhone = request.parentPhone,
        isSweepstakesTermsAgreed = request.isSweepstakesTermsAgreed,
    )

    fun mapReserveRequest(
        deviceId: String,
        request: GamingReserveTimeRequest,
    ) = GamingReserveTimeRequestApiModel(
        player = PlayerInfoApiModel(
            firstName = request.player.firstName,
            lastName = request.player.lastName,
            phone = request.player.phone,
            email = request.player.email,
            age = request.player.age,
            deviceId = deviceId,
            // Default values are not encoded by KTOR Json serializer however the API currently requires this field
            mediaNumber = "",
        ),
        parkId = request.parkId,
        stationType = request.stationType,
        timeslot = request.timeslot,
    )

    fun mapReservationConfirmation(
        reservation: ReservationConfirmationApiModel,
    ) = ReservationConfirmation(
        id = reservation.id,
        blockId = reservation.blockId,
        startTime = reservation.startTime.parseDateTime(),
        endTime = reservation.endTime.parseDateTime(),
        stationType = reservation.stationType,
        gamerHouseId = reservation.gamerHouseId,
        gamerHouseName = reservation.locationName,
        parkId = reservation.parkId,
    )

    fun mapDbReservation(
        reservation: GamingReservationDbModel,
    ) = GamingReservation(
        id = reservation.id,
        player = PlayerInfo(
            firstName = reservation.firstName,
            lastName = reservation.lastName,
            email = reservation.email,
            phone = reservation.phone,
            age = reservation.age,
        ),
        startTime = reservation.startTime.parseDateTime(),
        endTime = reservation.endTime.parseDateTime(),
        stationType = reservation.stationType,
        location = reservation.location,
    )

    fun mapReservationToDbModel(
        reservation: ReservationApiModel,
    ) = GamingReservationDbModel(
        id = reservation.id,
        firstName = reservation.player.firstName,
        lastName = reservation.player.lastName,
        email = reservation.player.email,
        phone = reservation.player.phone.orEmpty(),
        age = reservation.player.age,
        startTime = reservation.block.startTime,
        endTime = reservation.block.endTime,
        stationType = reservation.block.stationType,
        location = reservation.locationName,
    )

    fun mapReservationConfirmationToReservationDbModel(
        confirmation: ReservationConfirmation,
        player: PlayerInfo,
    ) = GamingReservationDbModel(
        id = confirmation.id,
        firstName = player.firstName,
        lastName = player.lastName,
        email = player.email,
        phone = player.phone,
        age = player.age,
        startTime = confirmation.startTime.format(API_DATE_TIME),
        endTime = confirmation.endTime.format(API_DATE_TIME),
        stationType = confirmation.stationType,
        location = confirmation.gamerHouseName,
    )
}
