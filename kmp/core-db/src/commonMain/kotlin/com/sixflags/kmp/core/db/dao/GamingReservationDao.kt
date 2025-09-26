package com.sixflags.kmp.core.db.dao

import com.sixflags.kmp.core.db.GamingReservationDbModel
import kotlinx.coroutines.flow.Flow

interface GamingReservationDao {

    fun getReservationById(id: Long): GamingReservationDbModel?

    fun getAllReservations(): List<GamingReservationDbModel>

    fun observeAllReservations(): Flow<List<GamingReservationDbModel>>

    fun addReservations(reservations: List<GamingReservationDbModel>)

    fun addReservation(reservation: GamingReservationDbModel)

    fun replaceAllReservations(reservations: List<GamingReservationDbModel>)

    fun removeAllReservations()

    fun removeReservation(id: Long)
}
