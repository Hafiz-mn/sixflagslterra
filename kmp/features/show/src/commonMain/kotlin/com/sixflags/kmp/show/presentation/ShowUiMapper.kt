package com.sixflags.kmp.show.presentation

import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.show.model.Show
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.domain.show.model.ShowType
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOWS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SHOW_TYPE_ALL_LABEL
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.DateTimeUtils
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel
import com.sixflags.kmp.show.presentation.model.ShowUiModel
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailUiModel
import com.sixflags.kmp.show.presentation.showlist.model.ShowTypeFilterUiModel
import com.soywiz.klock.DateTime

internal class ShowUiMapper(
    private val stringResolver: StringResolver,
    private val dateTimeProvider: DateTimeProvider,
    private val localeProvider: LocaleProvider,
) {

    fun mapShowPreview(show: ShowPreview): ShowUiModel {
        return ShowUiModel(
            id = show.id,
            name = show.name,
            thumbnailUrl = when {
                isShowUpcoming(show) -> show.portraitImageUrl
                else -> show.landscapeImageUrl
            },
            locationInPark = show.locationInPark,
            type = mapShowType(show.type),
            startTimes = show.startTimes.map(::mapShowStartTime),
            isUpcoming = isShowUpcoming(show),
            sponsor = show.sponsor?.toUiModel(stringResolver = stringResolver),
        )
    }

    private fun isShowUpcoming(show: ShowPreview): Boolean {
        return show.startTimes.any {
            val now = dateTimeProvider.now()
            it.date == now.date && it > now
        }
    }

    fun mapShow(show: Show): ShowDetailUiModel {
        return ShowDetailUiModel(
            name = show.name,
            imageUrl = show.thumbnailUrl,
            date = mapShowDate(show.startTimes),
            type = show.type.labelText(stringResolver),
            locationInPark = show.locationInPark,
            location = show.location?.let {
                LocationUiModel(
                    latitude = it.latitude,
                    longitude = it.longitude,
                )
            },
            description = show.longDescription,
            sponsor = show.sponsor?.toUiModel(stringResolver = stringResolver),
            id = show.id,
        )
    }

    fun createShowListTitle(park: Park): String {
        return stringResolver.resolve(SHOWS_TITLE, arrayOf(park.name))
    }

    fun createShowListFilters(showTypes: Set<ShowType>): List<ShowTypeFilterUiModel> {
        return buildList {
            if (showTypes.size > 1) {
                add(
                    ShowTypeFilterUiModel(
                        type = null,
                        label = stringResolver.resolve(SHOW_TYPE_ALL_LABEL),
                        isSelected = true,
                    ),
                )

                listOf(
                    ShowType.ENTERTAINMENT,
                    ShowType.MEET_AND_GREET,
                    ShowType.SHOWS,
                ).filter { showTypes.contains(it) }.forEach {
                    add(
                        ShowTypeFilterUiModel(
                            type = it.let(::mapShowType),
                            label = it.labelText(stringResolver),
                            isSelected = false,
                        ),
                    )
                }
            }
        }
    }

    fun mapShowType(showType: ShowType): ShowTypeUiModel {
        return when (showType) {
            ShowType.MEET_AND_GREET -> ShowTypeUiModel.MEET_AND_GREET
            ShowType.ENTERTAINMENT -> ShowTypeUiModel.ENTERTAINMENT
            ShowType.SHOWS -> ShowTypeUiModel.SHOWS
            ShowType.UNKNOWN -> ShowTypeUiModel.UNKNOWN
        }
    }

    fun mapShowTypeUiModel(showType: ShowTypeUiModel): ShowType {
        return when (showType) {
            ShowTypeUiModel.MEET_AND_GREET -> ShowType.MEET_AND_GREET
            ShowTypeUiModel.ENTERTAINMENT -> ShowType.ENTERTAINMENT
            ShowTypeUiModel.SHOWS -> ShowType.SHOWS
            ShowTypeUiModel.UNKNOWN -> ShowType.UNKNOWN
        }
    }

    private fun mapShowStartTime(time: DateTime): String {
        return if (dateTimeProvider.now().date == time.date) {
            time.format(localeProvider.getDisplayTimeFormat())
        } else {
            time.format(localeProvider.getDisplayNamedMonthDayAndTimeFormat())
        }
    }

    fun mapShowDate(dates: List<DateTime>): String? {
        return if (dates.isNotEmpty()) {
            val start = dates.first()
            val end = dates.last()

            return if (start.date == end.date) {
                start.format(localeProvider.getDisplayNamedMonthAndDayFormat())
            } else if (start.month == end.month) {
                stringResolver.resolve(
                    id = DATE_RANGE_CONTENT,
                    args = arrayOf(
                        start.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                        end.format(DateTimeUtils.DISPLAY_DAY),
                    ),
                )
            } else {
                stringResolver.resolve(
                    id = DATE_RANGE_CONTENT,
                    args = arrayOf(
                        start.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                        end.format(localeProvider.getDisplayNamedMonthAndDayFormat()),
                    ),
                )
            }
        } else {
            null
        }
    }
}
