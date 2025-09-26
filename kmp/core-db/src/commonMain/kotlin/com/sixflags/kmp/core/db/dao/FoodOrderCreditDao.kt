package com.sixflags.kmp.core.db.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.withContext

class FoodOrderCreditDao(
    dbRef: SixFlagsDb,
    private val dispatcherProvider: DispatcherProvider,
) {
    private val queries = dbRef.foodOrderCreditDbModelQueries

    fun observeCredits() = queries
        .getAllCredits()
        .asFlow()
        .mapToList(dispatcherProvider.io())

    suspend fun getCredits() = withContext(dispatcherProvider.io()) {
        queries.getAllCredits().executeAsList()
    }

    suspend fun addCredit(
        id: String,
        bagLineId: String,
        creditType: String,
        folioId: String,
        tenderType: String,
        creditItemId: String,
    ) {
        withContext(dispatcherProvider.io()) {
            queries.addCredit(id, bagLineId, creditType, folioId, tenderType, creditItemId)
        }
    }

    suspend fun removeCredit(id: String) {
        withContext(dispatcherProvider.io()) {
            queries.removeCredit(id)
        }
    }

    suspend fun removeAllCredits() {
        withContext(dispatcherProvider.io()) {
            queries.removeAllCredits()
        }
    }
}
