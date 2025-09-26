package com.sixflags.kmp.core.db.dao

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.data.EnvironmentChangeListener
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.db.dao.model.VNTokenDbModel
import com.sixflags.kmp.core.utils.DispatcherProvider
import io.ktor.util.decodeBase64String
import io.ktor.util.encodeBase64
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TokenDao(
    dbRef: SixFlagsDb,
    private val dispatcherProvider: DispatcherProvider,
    private val json: Json,
) : EnvironmentChangeListener {

    private val queries = dbRef.vNTokenDbModelQueries

    override fun onEnvironmentChange() {
        queries.removeAllTokens()
    }

    /**
     * Returns the existing VenueNext token, if it exists in the database.
     */
    suspend fun getCurrentToken(): VNTokenDbModel? {
        return withContext(dispatcherProvider.io()) {
            queries.getToken().executeAsOneOrNull()?.decodeBase64String()?.let { decodedToken ->
                json.decodeFromString(decodedToken)
            }
        }
    }

    /**
     * Sets the VenueNext [token] in the database, ensuring to remove any existing tokens
     * before saving. We should only ever have one token per device (assuming we only have one
     * user per device)
     */
    suspend fun setToken(token: VNAccessTokenApiModel) {
        val dbModel = token.toDbModel()
        withContext(dispatcherProvider.io()) {
            val encodedToken = json.encodeToString(dbModel).encodeBase64()
            // Remove any existing tokens before setting the new token
            queries.removeAllTokens()
            queries.insertToken(encodedToken)
        }
    }

    suspend fun clearToken() {
        withContext(dispatcherProvider.io()) {
            queries.removeAllTokens()
        }
    }
}

private fun VNAccessTokenApiModel.toDbModel(): VNTokenDbModel {
    return VNTokenDbModel(
        userId = userId,
        deviceId = deviceId,
        authToken = authToken,
        authTokenSecret = authTokenSecret,
        secretId = secretId,
    )
}
