package com.sixflags.kmp.core.domain.map

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.map.model.MapCategory
import com.sixflags.kmp.core.domain.map.model.MapLocation
import com.sixflags.kmp.core.model.Location

interface MapRepository {

    suspend fun getMapLocation(mapId: Int, markerId: Int): RepositoryResult<MapLocation>

    suspend fun getDefaultCategories(mapId: Int): RepositoryResult<List<Int>>

    suspend fun sanitizeCategories(mapId: Int, categories: List<Int>): RepositoryResult<List<Int>>

    suspend fun getMapCenter(mapId: Int): RepositoryResult<Location>

    fun hasDisplayedBanner(parkId: Int): RepositoryResult<Boolean>

    fun setDisplayedBanner(parkId: Int)

    /**
     * Tries to generate a static preview image for a map's interactive map. In the
     * case of a failure, sends back the fallback URL that's passed in as `defaultUrl`.
     */
    suspend fun getMapPreviewThumbnailUrl(
        concept3dMapId: Int,
        target: Location? = null,
        defaultUrl: String,
    ): RepositoryResult<String>

    suspend fun generateFilters(
        mapId: Int,
    ): RepositoryResult<List<MapCategory>>

    suspend fun getAllCategories(
        mapId: Int,
        selectedCategories: List<Int>,
    ): RepositoryResult<List<Int>>

    fun clearCache()
}
