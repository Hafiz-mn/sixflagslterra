package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.map.model.MapCategory
import com.sixflags.kmp.core.domain.map.model.MapLocation
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.test.FakeRepository
import kotlinx.coroutines.delay

class FakeMapRepository(
    override val isError: Boolean,
    private val hasMapBannerBeenDisplayed: Boolean = false,
) : MapRepository, FakeRepository {

    override suspend fun getMapLocation(mapId: Int, markerId: Int): RepositoryResult<MapLocation> {
        // Delay added to prevent state updates getting conflated while running tests
        delay(100)
        return repositoryResult { fakeMapLocations.first { it.id == markerId } }
    }

    override suspend fun getDefaultCategories(mapId: Int): RepositoryResult<List<Int>> {
        return repositoryResult { fakeDefaultCategories }
    }

    override suspend fun sanitizeCategories(
        mapId: Int,
        categories: List<Int>,
    ): RepositoryResult<List<Int>> {
        return repositoryResult { fakeDefaultCategories }
    }

    override suspend fun getMapCenter(mapId: Int): RepositoryResult<Location> {
        return repositoryResult { fakeMapCenter }
    }

    override fun hasDisplayedBanner(parkId: Int): RepositoryResult<Boolean> {
        return repositoryResult { hasMapBannerBeenDisplayed }
    }

    override fun setDisplayedBanner(parkId: Int) {
        // No-op
    }

    override suspend fun getMapPreviewThumbnailUrl(
        concept3dMapId: Int,
        target: Location?,
        defaultUrl: String,
    ): RepositoryResult<String> {
        return repositoryResult {
            "https://staticmap.concept3d.com/map/static-map/?map=2048&loc=674432&scale=2&&zoom=18"
        }
    }

    override suspend fun generateFilters(mapId: Int): RepositoryResult<List<MapCategory>> {
        return repositoryResult { fakeMapCategories }
    }

    override suspend fun getAllCategories(
        mapId: Int,
        selectedCategories: List<Int>,
    ): RepositoryResult<List<Int>> {
        return repositoryResult { fakeChildIds }
    }

    override fun clearCache() {}

    companion object {
        val fakeMapCategories = listOf(
            MapCategory(
                id = 1,
                name = "Attractions",
                children = listOf(
                    MapCategory(
                        id = 2,
                        name = "Rides",
                        children = emptyList(),
                    ),
                ),
            ),
            MapCategory(
                id = 3,
                name = "Dining",
                children = listOf(
                    MapCategory(
                        id = 4,
                        name = "Snacks",
                        children = emptyList(),
                    ),
                    MapCategory(
                        id = 5,
                        name = "Meals",
                        children = emptyList(),
                    ),
                ),
            ),
            MapCategory(
                id = 6,
                name = "Map Edits",
                children = emptyList(),
            ),
        )

        val fakeMapLocations = listOf(
            MapLocation(
                id = 1,
                categoryId = 1,
                name = "Ride",
                referenceId = "ride/1",
                coordinates = Location(33.7644, -84.5479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 2,
                categoryId = 2,
                name = "Event",
                referenceId = "event/1",
                coordinates = Location(33.7654, -84.5479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 3,
                categoryId = 3,
                name = "Dining",
                referenceId = "dining/1",
                coordinates = Location(33.7664, -84.5479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 4,
                categoryId = 4,
                name = "Shop",
                referenceId = "shop/1",
                coordinates = Location(33.7674, -84.5479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 5,
                categoryId = 5,
                name = "Place",
                referenceId = "3232",
                coordinates = Location(33.7684, -84.1479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 6,
                categoryId = 5,
                name = "Event",
                referenceId = "event/3232",
                coordinates = Location(33.7684, -84.2479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 7,
                categoryId = 7,
                name = "Event",
                referenceId = "event/4",
                coordinates = Location(33.7684, -84.3479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            MapLocation(
                id = 8,
                categoryId = 8,
                name = "Restroom",
                referenceId = "",
                coordinates = Location(33.7684, -84.3479),
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
        )

        val fakeDefaultCategories = listOf(67943, 67925)

        val fakeMapCenter = Location(34.42646537006, -118.59687566757)

        val fakeChildIds = listOf(67943, 67925, 66047, 66546, 66547, 66049)
    }
}
