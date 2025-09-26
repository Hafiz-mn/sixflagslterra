package com.sixflags.kmp.core.ui.presentation.gaming

import com.sixflags.kmp.core.domain.gaming.model.GameType
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DATE_RANGE_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMINGCONFIRMATION_GAMENAME_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMINGCONFIRMATION_LOCATION_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMINGCONFIRMATION_TIMESLOT_TITLE
import com.sixflags.kmp.core.ui.extensions.asLabel
import com.sixflags.kmp.core.ui.presentation.gaming.model.GamingInfoUiModel
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.soywiz.klock.DateTime

class GamingReservationUiMapper(
    private val stringResolver: StringResolver,
    private val localeProvider: LocaleProvider,
) {

    fun mapInfo(
        reservation: GamingReservation,
    ): List<GamingInfoUiModel> {
        return listOfNotNull(
            GamingInfoUiModel(
                label = stringResolver.resolve(GAMINGCONFIRMATION_TIMESLOT_TITLE),
                value = mapTimeSlot(reservation.startTime, reservation.endTime),
                valueUiTag = TIME_SLOT_TAG,
            ),
            GamingInfoUiModel(
                label = stringResolver.resolve(GAMINGCONFIRMATION_GAMENAME_TITLE),
                value = mapGameTypeToName(reservation.stationType),
                valueUiTag = GAME_TAG,
            ),
            reservation.location?.let { location ->
                GamingInfoUiModel(
                    label = stringResolver.resolve(GAMINGCONFIRMATION_LOCATION_TITLE),
                    value = location,
                    valueUiTag = LOCATION_TAG,
                )
            },
        )
    }

    private fun mapTimeSlot(startTime: DateTime, endTime: DateTime): String {
        return stringResolver.resolve(
            DATE_RANGE_CONTENT,
            arrayOf(
                startTime.format(localeProvider.getDisplayTimeFormat()),
                endTime.format(localeProvider.getDisplayTimeFormat()),
            ),
        )
    }

    private fun mapGameTypeToName(stationType: Int): String {
        val gameType = GameType.fromId(stationType)
        return gameType.asLabel(stringResolver)
    }
}

private const val TIME_SLOT_TAG = "auto_TimeSlot"
private const val GAME_TAG = "auto_YourGame"
private const val LOCATION_TAG = "auto_Location"
