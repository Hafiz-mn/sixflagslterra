package com.sixflags.kmp.map.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.test.FakeApi
import com.sixflags.kmp.core.test.fakes.FakeMapRepository.Companion.fakeDefaultCategories
import com.sixflags.kmp.map.data.api.MapApi
import com.sixflags.kmp.map.data.api.model.CategoryApiModel
import com.sixflags.kmp.map.data.api.model.ConfigApiModel
import com.sixflags.kmp.map.data.api.model.LocationApiModel

internal class FakeMapApi(
    override val isError: Boolean,
) : FakeApi, MapApi {

    override suspend fun fetchConfig(mapId: Int): ApiResult<ConfigApiModel> {
        return apiResult { fakeConfig }
    }

    override suspend fun fetchCategories(mapId: Int): ApiResult<List<CategoryApiModel>> {
        return apiResult { fakeCategories }
    }

    override suspend fun fetchDefaultCategories(mapId: Int): ApiResult<List<Int>> {
        return apiResult { fakeDefaultCategories }
    }

    override suspend fun fetchLocations(mapId: Int): ApiResult<List<LocationApiModel>> {
        return apiResult { fakeLocations }
    }

    override suspend fun fetchChildIds(mapId: Int): ApiResult<Map<String, List<Int>>> {
        return apiResult { fakeChildIdsMap }
    }

    companion object {
        val fakeConfig = ConfigApiModel(
            name = "Six Flags Magic Mountain Map",
            centerLat = 34.42646537006,
            centerLong = -118.59687566757,
        )

        val fakeDefaultCategories = listOf(2, 3, 4, 5, 6)

        val fakeCategories = listOf(
            CategoryApiModel(
                id = 1,
                name = "Attractions",
                parentId = 0,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 2,
                name = "Rides",
                parentId = 1,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 3,
                name = "Thrill Rides",
                parentId = 2,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 4,
                name = "Dining",
                parentId = 0,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 5,
                name = "Snacks",
                parentId = 3,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 6,
                name = "Meals",
                parentId = 3,
                isHidden = 0,
            ),
            CategoryApiModel(
                id = 7,
                name = "Map Edits",
                parentId = 0,
                isHidden = 1,
            ),
        )

        val fakeLocations = listOf(
            LocationApiModel(
                id = 1,
                categoryId = 1,
                name = "Ride",
                referenceId = listOf(
                    "ride/1",
                ),
                latitude = 33.7644,
                longitude = -84.5479,
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            LocationApiModel(
                id = 2,
                categoryId = 2,
                name = "Event",
                referenceId = listOf(
                    "event/1",
                ),
                latitude = 33.7654,
                longitude = -84.5479,
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            LocationApiModel(
                id = 3,
                categoryId = 3,
                name = "Dining",
                referenceId = listOf(
                    "dining/1",
                ),
                latitude = 33.7664,
                longitude = -84.5479,
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            LocationApiModel(
                id = 4,
                categoryId = 4,
                name = "Shop",
                referenceId = listOf(
                    "shop/1",
                ),
                latitude = 33.7674,
                longitude = -84.5479,
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
            LocationApiModel(
                id = 5,
                categoryId = 5,
                name = "Place",
                referenceId = listOf(
                    "3232",
                ),
                latitude = 33.7684,
                longitude = -84.1479,
                icon = "https://cms.concept3d.com/assets/icon.png",
            ),
        )

        val fakeChildIdsMap = mapOf(
            "66047" to listOf(66047, 66546, 66547),
            "66049" to listOf(66049),
        )
    }
}
