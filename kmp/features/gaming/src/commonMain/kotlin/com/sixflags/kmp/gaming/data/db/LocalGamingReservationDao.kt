package com.sixflags.kmp.gaming.data.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sixflags.kmp.core.db.GamingReservationDbModel
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.dao.GamingReservationDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

internal class LocalGamingReservationDao(
    private val dbRef: SixFlagsDb,
) : GamingReservationDao {

    private val reservationQueries = dbRef.gamingReservationDbModelQueries

    override fun getReservationById(id: Long): GamingReservationDbModel? {
        return reservationQueries.getReservationById(id).executeAsOneOrNull()
    }

    override fun getAllReservations(): List<GamingReservationDbModel> {
        return reservationQueries.getAllReservations().executeAsList()
    }

    override fun observeAllReservations(): Flow<List<GamingReservationDbModel>> {
        return reservationQueries.getAllReservations().asFlow().mapToList(Dispatchers.IO)
    }

    override fun addReservations(reservations: List<GamingReservationDbModel>) {
        dbRef.transaction {
            reservations.forEach { reservation ->
                insertReservation(reservation)
            }
        }
    }

    override fun addReservation(reservation: GamingReservationDbModel) {
        insertReservation(reservation)
    }

    override fun replaceAllReservations(reservations: List<GamingReservationDbModel>) {
        dbRef.transaction {
            reservationQueries.removeAllReservations()
            reservations.forEach { reservation ->
                insertReservation(reservation)
            }
        }
    }

    override fun removeAllReservations() {
        reservationQueries.removeAllReservations()
    }

    override fun removeReservation(id: Long) {
        reservationQueries.removeReservation(id)
    }

    private fun insertReservation(reservation: GamingReservationDbModel) {
        reservationQueries.insertReservation(
            id = reservation.id,
            firstName = reservation.firstName,
            lastName = reservation.lastName,
            email = reservation.email,
            age = reservation.age,
            phone = reservation.phone,
            startTime = reservation.startTime,
            endTime = reservation.endTime,
            stationType = reservation.stationType,
            location = reservation.location,
        )
    }
}
