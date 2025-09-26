package com.sixflags.kmp.map.domain

import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.data.api.core.model.map
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult.Companion.success
import com.sixflags.kmp.core.api.domain.executeCatching
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.fromException
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.map.model.MapCategory
import com.sixflags.kmp.core.domain.map.model.MapConfig
import com.sixflags.kmp.core.domain.map.model.MapLocation
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.map.data.api.MapApi
import com.sixflags.kmp.map.data.api.model.CategoryApiModel
import com.sixflags.kmp.map.data.api.model.ConfigApiModel
import com.sixflags.kmp.map.domain.MapConstants.staticMapUrl
import kotlinx.coroutines.withContext

internal class LocalMapRepository(
    private val dispatcherProvider: DispatcherProvider,
    private val mapApi: MapApi,
    private val locationHandler: LocationHandler,
    private val mapper: MapRepositoryMapper,
    private val settingsDao: SettingsDao,
) : MapRepository {

    private var cachedLocations: Map<Int, MapLocation>? = null

    private var cachedCategories: List<MapCategory>? = null

    private var cachedMapConfig: MapConfig? = null

    private var cachedChildIds: Map<String, List<Int>>? = null

    override suspend fun generateFilters(mapId: Int): RepositoryResult<List<MapCategory>> {
        if (cachedCategories != null) {
            return success(cachedCategories!!)
        } else {
            val allCategories = fetchCategories(mapId = mapId).result.orEmpty()

            // Categories with `parent` = 0 and `isHidden` = 0 (false) are parent / top-level categories
            val parentCategories = allCategories.filter {
                it.isHidden == 0 && it.parentId == 0
            }

            // Map of a category's `parentId` pointing to a list of categories that have it as a parent (ie. its children)
            val categoriesMap = allCategories.groupBy { category -> category.parentId }

            cachedCategories = parentCategories.map { category ->
                val children = categoriesMap[category.id]
                if (children.isNullOrEmpty()) {
                    mapper.mapCategoryApiModel(apiModel = category)
                } else {
                    mapper.mapCategoryApiModel(apiModel = category, children = children)
                }
            }

            return success(cachedCategories!!)
        }
    }

    private suspend fun fetchCategories(mapId: Int): RepositoryResult<List<CategoryApiModel>> {
        return withContext(dispatcherProvider.io()) {
            mapApi.fetchCategories(mapId = mapId).asRepositoryResult()
        }
    }

    override suspend fun getMapLocation(mapId: Int, markerId: Int): RepositoryResult<MapLocation> {
        return if (cachedLocations != null) {
            // Safe double bang due to the null check on top
            return success(cachedLocations!![markerId]!!)
        } else {
            fetchLocations(mapId).flatMap { locations ->
                val location = locations.firstOrNull { markerId == it.id }
                location ?: error(
                    RepositoryError.fromException(
                        NullPointerException("Marker ID not found"),
                        null,
                    ),
                )
            }
        }
    }

    private suspend fun fetchLocations(mapId: Int): RepositoryResult<List<MapLocation>> {
        return withContext(dispatcherProvider.io()) {
            mapApi.fetchLocations(mapId).map { locations ->
                locations.map { mapper.mapLocationApiModel(apiModel = it, mapId = mapId) }
            }.asRepositoryResult()
                .also { locationsResult ->
                    cachedLocations = locationsResult.result?.associateBy { it.id }
                }
        }
    }

    override suspend fun getDefaultCategories(mapId: Int): RepositoryResult<List<Int>> {
        // Fetch default categories for current Map (as configured in the C3D CMS)
        val defaultCategoryIds = fetchDefaultCategories(mapId = mapId).result.orEmpty()
        return sanitizeCategories(mapId, defaultCategoryIds)
    }

    override suspend fun sanitizeCategories(
        mapId: Int,
        categories: List<Int>,
    ): RepositoryResult<List<Int>> {
        // Get or generate filters for current Map
        val mapCategories = generateFilters(mapId).result.orEmpty()

        // Filter default categories to generate a "true" list of default categories.
        // This is required since the schema for categories on C3D's CMS allows for
        // infinite nesting while the mobile app only caters to single-level deep nesting.
        // Hence, we filter the default categories fetched from the API and only pick the
        // categories that exist in the categories hierarchy on mobile.
        val filteredCategories = categories.filter { id ->
            // IDs for childless parent categories
            val childlessParentIds = mapCategories.filter { it.children.isEmpty() }.map { it.id }
            // IDs for all child categories
            val childIds = mapCategories.flatMap { it.children }.map { it.id }
            // Check if a default category ID (as per C3D CMS) is a childless parent or child ID
            (childlessParentIds + childIds).contains(id)
        }

        return success(filteredCategories)
    }

    private suspend fun fetchDefaultCategories(mapId: Int): RepositoryResult<List<Int>> {
        return withContext(dispatcherProvider.io()) {
            mapApi.fetchDefaultCategories(mapId = mapId).asRepositoryResult()
        }
    }

    override suspend fun getMapPreviewThumbnailUrl(
        concept3dMapId: Int,
        target: Location?,
        defaultUrl: String,
    ): RepositoryResult<String> {
        return RepositoryResult.executeCatching {
            val allMapLocations = fetchLocations(concept3dMapId).result.orEmpty()
            val targetLocation = target ?: getMapConfig(concept3dMapId).result?.center
            val mapLocation = if (targetLocation != null) {
                allMapLocations.minBy {
                    locationHandler.getDistanceBetween(targetLocation, it.coordinates)
                }
            } else {
                allMapLocations.firstOrNull()
            }
            val imageUrl = if (mapLocation != null) {
                staticMapUrl(mapId = concept3dMapId, locationId = mapLocation.id)
            } else {
                defaultUrl
            }

            imageUrl
        }
    }

    override suspend fun getMapCenter(mapId: Int): RepositoryResult<Location> {
        return getMapConfig(mapId).flatMap { mapConfig -> mapConfig.center }
    }

    override fun hasDisplayedBanner(parkId: Int): RepositoryResult<Boolean> {
        val viewedParkIdsString = settingsDao.viewedParkIds.orEmpty()
        val viewedParkIds = viewedParkIdsString.split(VIEWED_PARK_IDS_DELIMITER)
        return success(parkId.toString() in viewedParkIds)
    }

    override fun setDisplayedBanner(parkId: Int) {
        val viewedParkIdsString = settingsDao.viewedParkIds.orEmpty()
        val viewedParkIds = viewedParkIdsString.split(VIEWED_PARK_IDS_DELIMITER)
        if (parkId.toString() !in viewedParkIds) {
            val updatedViewedParkIds = viewedParkIds + parkId.toString()
            val updatedViewedParkIdsString = updatedViewedParkIds.joinToString(
                VIEWED_PARK_IDS_DELIMITER,
            )
            settingsDao.viewedParkIds = updatedViewedParkIdsString
        }
    }

    private suspend fun getMapConfig(mapId: Int): RepositoryResult<MapConfig> {
        return if (cachedMapConfig != null) {
            success(cachedMapConfig!!)
        } else {
            fetchMapConfig(mapId).flatMap(mapper::mapConfig).also { cachedMapConfig = it.result }
        }
    }

    private suspend fun fetchMapConfig(mapId: Int): RepositoryResult<ConfigApiModel> {
        return withContext(dispatcherProvider.io()) {
            mapApi.fetchConfig(mapId = mapId).asRepositoryResult()
        }
    }

    override suspend fun getAllCategories(
        mapId: Int,
        selectedCategories: List<Int>,
    ): RepositoryResult<List<Int>> {
        val allChildIds = cachedChildIds ?: fetchAllChildIdsMap(mapId).result.orEmpty()
        val categories = mutableListOf<Int>()
        selectedCategories.forEach { cat ->
            categories.addAll(allChildIds[cat.toString()].orEmpty())
        }
        return success(categories)
    }

    private suspend fun fetchAllChildIdsMap(mapId: Int): RepositoryResult<Map<String, List<Int>>> {
        return withContext(dispatcherProvider.io()) {
            mapApi.fetchChildIds(mapId = mapId)
                .asRepositoryResult()
                .also { cachedChildIds = it.result }
        }
    }

    override fun clearCache() {
        cachedLocations = null
        cachedCategories = null
        cachedMapConfig = null
    }
}

private const val VIEWED_PARK_IDS_DELIMITER = "//"
