package com.sixflags.kmp.map.domain

import com.sixflags.kmp.core.domain.map.model.MapCategory
import com.sixflags.kmp.core.domain.map.model.MapConfig
import com.sixflags.kmp.core.domain.map.model.MapLocation
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.map.data.api.model.CategoryApiModel
import com.sixflags.kmp.map.data.api.model.ConfigApiModel
import com.sixflags.kmp.map.data.api.model.LocationApiModel
import com.sixflags.kmp.map.domain.MapConstants.locationIconUrl

internal class MapRepositoryMapper {

    fun mapCategoryApiModel(
        apiModel: CategoryApiModel,
        children: List<CategoryApiModel>,
    ): MapCategory {
        return MapCategory(
            id = apiModel.id,
            name = apiModel.name,
            children = mapCategoryApiModels(children),
        )
    }

    private fun mapCategoryApiModels(models: List<CategoryApiModel>): List<MapCategory> {
        return models.map(::mapCategoryApiModel)
    }

    fun mapCategoryApiModel(
        apiModel: CategoryApiModel,
    ): MapCategory {
        return MapCategory(
            id = apiModel.id,
            name = apiModel.name,
            children = emptyList(),
        )
    }

    fun mapLocationApiModel(
        apiModel: LocationApiModel,
        mapId: Int,
    ): MapLocation {
        return MapLocation(
            id = apiModel.id,
            categoryId = apiModel.categoryId,
            name = apiModel.name,
            // Concept3D seems to be returning a list of reference IDs even though
            // their CMS has a single text input available for referenceId
            referenceId = apiModel.referenceId.first(),
            coordinates = Location(
                latitude = apiModel.latitude,
                longitude = apiModel.longitude,
            ),
            icon = locationIconUrl(apiModel.icon, mapId),
        )
    }

    fun mapConfig(apiModel: ConfigApiModel): MapConfig {
        return MapConfig(
            name = apiModel.name,
            center = Location(
                latitude = apiModel.centerLat,
                longitude = apiModel.centerLong,
            ),
        )
    }
}
