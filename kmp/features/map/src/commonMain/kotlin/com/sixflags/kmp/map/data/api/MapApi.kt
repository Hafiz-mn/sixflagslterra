package com.sixflags.kmp.map.data.api

import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_API_KEY
import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_CHILD_IDS
import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_DEFAULTS
import com.sixflags.kmp.core.api.data.api.core.ApiQueryParams.PARAM_MAP_ID
import com.sixflags.kmp.core.api.data.api.core.Endpoints.CATEGORIES
import com.sixflags.kmp.core.api.data.api.core.Endpoints.CONFIG
import com.sixflags.kmp.core.api.data.api.core.Endpoints.LOCATIONS
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.map.SixFlagsBuildConfig.CONCEPT_3D_API_KEY
import com.sixflags.kmp.map.SixFlagsBuildConfig.CONCEPT_3D_BASE_URL
import com.sixflags.kmp.map.data.api.model.CategoryApiModel
import com.sixflags.kmp.map.data.api.model.ConfigApiModel
import com.sixflags.kmp.map.data.api.model.LocationApiModel
import io.ktor.client.HttpClient

internal interface MapApi {

    suspend fun fetchConfig(mapId: Int): ApiResult<ConfigApiModel>

    suspend fun fetchCategories(mapId: Int): ApiResult<List<CategoryApiModel>>

    suspend fun fetchDefaultCategories(mapId: Int): ApiResult<List<Int>>

    suspend fun fetchLocations(mapId: Int): ApiResult<List<LocationApiModel>>

    suspend fun fetchChildIds(mapId: Int): ApiResult<Map<String, List<Int>>>
}

internal class Concept3DMapApi internal constructor(
    private val client: HttpClient,
) : MapApi {

    override suspend fun fetchConfig(mapId: Int): ApiResult<ConfigApiModel> {
        return client.execute {
            get(
                baseUrl = CONCEPT_3D_BASE_URL,
                endpoint = CONFIG,
                queryParams = createQueryParams(mapId),
            )
        }
    }

    override suspend fun fetchCategories(mapId: Int): ApiResult<List<CategoryApiModel>> {
        return client.execute {
            get(
                baseUrl = CONCEPT_3D_BASE_URL,
                endpoint = CATEGORIES,
                queryParams = createQueryParams(mapId),
            )
        }
    }

    override suspend fun fetchDefaultCategories(mapId: Int): ApiResult<List<Int>> {
        val queryParams = createQueryParams(mapId).toMutableMap()
        queryParams[PARAM_DEFAULTS] = ""
        return client.execute {
            get(
                baseUrl = CONCEPT_3D_BASE_URL,
                endpoint = CATEGORIES,
                queryParams = queryParams,
            )
        }
    }

    override suspend fun fetchLocations(mapId: Int): ApiResult<List<LocationApiModel>> {
        return client.execute {
            get(
                baseUrl = CONCEPT_3D_BASE_URL,
                endpoint = LOCATIONS,
                queryParams = createQueryParams(mapId),
            )
        }
    }

    override suspend fun fetchChildIds(mapId: Int): ApiResult<Map<String, List<Int>>> {
        val queryParams = createQueryParams(mapId).toMutableMap()
        queryParams[PARAM_CHILD_IDS] = ""
        return client.execute {
            get(
                baseUrl = CONCEPT_3D_BASE_URL,
                endpoint = CATEGORIES,
                queryParams = queryParams,
            )
        }
    }

    private fun createQueryParams(mapId: Int): Map<String, Any> {
        return mapOf(
            PARAM_API_KEY to CONCEPT_3D_API_KEY,
            PARAM_MAP_ID to mapId,
        )
    }
}
