package com.sixflags.kmp.dining.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sixflags.kmp.core.db.BagItemDbModel
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

internal class BagDao(
    dbRef: SixFlagsDb,
    private val dispatcherProvider: DispatcherProvider,
) {

    private val queries = dbRef.bagItemDbModelQueries

    fun observeItemsInBag(): Flow<List<BagItemDbModel>> {
        return queries.getAllItemsInBag()
            .asFlow()
            .mapToList(Dispatchers.IO)
    }

    suspend fun getAllItemsInBag(): List<BagItemDbModel> {
        return withContext(dispatcherProvider.io()) {
            queries.getAllItemsInBag().executeAsList()
        }
    }

    suspend fun insertUpdateInBag(
        id: String? = null,
        itemId: String,
        quantity: Int,
        modifiers: List<MenuItemModifier>,
        unitPrice: Double,
    ) {
        withContext(dispatcherProvider.io()) {
            queries.insertUpdateItemInBag(
                id = id ?: UUID.randomUUIDAsString(),
                itemId = itemId,
                quantity = quantity.toLong(),
                modifiers = modifiers,
                unitPrice = unitPrice,
            )
        }
    }

    suspend fun clearBag() {
        withContext(dispatcherProvider.io()) {
            queries.clearBag()
        }
    }

    suspend fun getItemByLineId(lineId: String): BagItemDbModel {
        return withContext(dispatcherProvider.io()) {
            queries.getItemById(lineId).executeAsOne()
        }
    }

    suspend fun increaseItemQty(lineId: String) {
        withContext(dispatcherProvider.io()) {
            val item = queries.getItemById(lineId).executeAsOne()
            insertUpdateInBag(
                id = item.id,
                itemId = item.itemId,
                quantity = item.quantity.toInt().inc(),
                modifiers = item.modifiers,
                unitPrice = item.unitPrice,
            )
        }
    }

    suspend fun decreaseItemQty(lineId: String) {
        withContext(dispatcherProvider.io()) {
            val item = queries.getItemById(lineId).executeAsOne()
            insertUpdateInBag(
                id = item.id,
                itemId = item.itemId,
                quantity = item.quantity.toInt().dec(),
                modifiers = item.modifiers,
                unitPrice = item.unitPrice,
            )
        }
    }

    suspend fun removeItem(lineId: String) {
        withContext(dispatcherProvider.io()) {
            queries.removeItemFromBag(lineId)
        }
    }
}
