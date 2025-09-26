package com.sixflags.kmp.passes.data.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sixflags.kmp.core.db.FolioDbModel
import com.sixflags.kmp.core.db.FolioRedeemableDbModel
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.dao.FolioDao
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.FolioRedeemable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

internal class LocalFolioDao(
    private val dbRef: SixFlagsDb,
) : FolioDao {

    private val folioQueries = dbRef.folioDbModelQueries
    private val folioRedeemableQueries = dbRef.folioRedeemableDbModelQueries

    override fun observeAllFolios(): Flow<List<FolioDbModel>> =
        folioQueries.getAllFolios().asFlow().mapToList(Dispatchers.IO)

    override fun getFolioRedeemables(folioId: String): List<FolioRedeemableDbModel> {
        return folioRedeemableQueries.getRedeemablesForFolio(folioId).executeAsList()
    }

    override fun addFolios(folios: List<Folio>) {
        dbRef.transaction {
            folios.forEach { folio ->
                upsertFolio(folio)
            }
        }
    }

    override fun addFolio(folio: Folio) {
        dbRef.transaction {
            upsertFolio(folio)
        }
    }

    private fun upsertFolio(folio: Folio) {
        insertUpdateFolio(folio)
        folioRedeemableQueries.removeRedeemablesForFolio(folio.id)
        folio.redeemables.forEach { redeemable ->
            insertUpdateFolioRedeemable(folioId = folio.id, redeemable = redeemable)
        }
    }

    private fun insertUpdateFolio(folio: Folio) {
        folioQueries.insertFolio(
            id = folio.id,
            passTitle = folio.name,
            homeParkId = folio.homeParkId,
            firstName = folio.firstName,
            lastName = folio.lastName,
            mediaNumber = folio.mediaNumber,
            passType = folio.passType.name,
            passTypeId = folio.passTypeId?.toLong(),
            passLevel = folio.passLevel.name,
            parkIds = folio.parkIds,
            hasLoyalty = folio.hasMembershipLoyalty,
            colorCode = folio.colorCode,
            rawPassLevel = folio.rawPassLevel,
            hasParkingCoupon = folio.hasActiveParkingCoupon,
            isActive = folio.isFolioActive,
            redemptionDate = folio.redemptionDate,
            isAllParkPassport = folio.isAllParkPassport,
        )
    }

    private fun insertUpdateFolioRedeemable(folioId: String, redeemable: FolioRedeemable) {
        folioRedeemableQueries.insertUpdateRedeemables(
            id = redeemable.id,
            folioId = folioId,
            validRange = redeemable.validityRange,
            type = redeemable.type.name,
            passTypeId = redeemable.passTypeId?.toLong(),
            name = redeemable.title,
            licensePlate = redeemable.licensePlate,
            licensePlate2 = redeemable.licensePlate2,
            hasSpeedy = redeemable.hasSpeedy,
            isAllParkPassport = redeemable.isAllParkPassport,
        )
    }

    override fun getFolioById(folioId: String): FolioDbModel? {
        return folioQueries.getFolioById(folioId).executeAsOneOrNull()
    }

    override fun getAllFolios(): List<FolioDbModel> {
        return folioQueries.getAllFolios().executeAsList()
    }

    override fun removeAllFolios() {
        folioQueries.removeAllFolios()
    }

    override fun updateFolioMedia(folioId: String, newMediaNumber: String) {
        folioQueries.updateFolioMedia(
            mediaNumber = newMediaNumber,
            id = folioId,
        )
    }

    override fun updateFolioActivation(isActive: Boolean, folioId: String) {
        folioQueries.updateFolioActivation(
            isActive = isActive,
            id = folioId,
        )
    }
}
