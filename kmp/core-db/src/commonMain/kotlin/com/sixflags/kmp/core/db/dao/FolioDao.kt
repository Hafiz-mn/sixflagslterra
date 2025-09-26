package com.sixflags.kmp.core.db.dao

import com.sixflags.kmp.core.db.FolioDbModel
import com.sixflags.kmp.core.db.FolioRedeemableDbModel
import com.sixflags.kmp.core.domain.model.Folio
import kotlinx.coroutines.flow.Flow

interface FolioDao {

    fun getAllFolios(): List<FolioDbModel>

    fun observeAllFolios(): Flow<List<FolioDbModel>>

    fun addFolios(folios: List<Folio>)

    fun addFolio(folio: Folio)

    fun getFolioRedeemables(folioId: String): List<FolioRedeemableDbModel>

    fun getFolioById(folioId: String): FolioDbModel?

    fun removeAllFolios()

    fun updateFolioMedia(folioId: String, newMediaNumber: String)

    fun updateFolioActivation(isActive: Boolean, folioId: String)
}
