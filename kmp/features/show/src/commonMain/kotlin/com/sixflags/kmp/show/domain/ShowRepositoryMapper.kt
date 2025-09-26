package com.sixflags.kmp.show.domain

import com.sixflags.kmp.core.api.data.api.core.model.toLocationApiModel
import com.sixflags.kmp.core.api.data.api.core.stripHtmlTags
import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.domain.show.model.ShowType
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.show.data.api.model.ShowApiModel
import com.sixflags.kmp.show.data.api.model.ShowPreviewApiModel
import com.sixflags.kmp.show.data.api.model.ShowTypeApiModel

internal class ShowRepositoryMapper {

    fun mapShowPreview(show: ShowPreviewApiModel): ShowPreview {
        return ShowPreview(
            id = show.id,
            name = show.name,
            description = show.description.orEmpty(),
            locationInPark = show.locationInPark,
            portraitImageUrl = show.portraitImageUrl
                ?: show.images.firstOrNull()?.imageUrl.orEmpty(),
            landscapeImageUrl = show.landscapeImageUrl
                ?: show.images.firstOrNull()?.imageUrl.orEmpty(),
            startTimes = show.startTimes.map { it.parseDateTime() }.sorted(),
            type = show.showType.firstOrNull().let(::mapShowType),
            isFeatured = show.isFeatured,
            sponsor = Sponsor(
                logoUrl = show.sponsor?.logo,
            ),
        )
    }

    fun mapShow(show: ShowApiModel): Show {
        return Show(
            id = show.id,
            name = show.name,
            description = show.description,
            longDescription = show.longDescription?.stripHtmlTags(),
            locationInPark = show.locationInPark,
            location = show.location?.toLocationApiModel()?.let {
                Location(it.latitude, it.longitude)
            },
            thumbnailUrl = show.squareImageUrl ?: show.thumbnailUrl.orEmpty(),
            imageUrl = show.landscapeImageUrl
                ?: show.images.firstOrNull()?.imageUrl.orEmpty(),
            startTimes = show.startTimes.map { it.parseDateTime() }.sorted(),
            type = show.showType.firstOrNull().let(::mapShowType),
            isFeatured = show.isFeatured,
            sponsor = Sponsor(
                logoUrl = show.sponsor?.logo,
            ),
        )
    }

    private fun mapShowType(showType: ShowTypeApiModel?) = when (showType) {
        ShowTypeApiModel.MEET_AND_GREET -> ShowType.MEET_AND_GREET
        ShowTypeApiModel.ENTERTAINMENT -> ShowType.ENTERTAINMENT
        ShowTypeApiModel.SHOWS -> ShowType.SHOWS
        else -> ShowType.UNKNOWN
    }
}
