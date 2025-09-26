package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.gaming.model.GameType
import com.sixflags.kmp.core.domain.gaming.model.GameType.FIFA
import com.sixflags.kmp.core.domain.gaming.model.GameType.FORTNITE
import com.sixflags.kmp.core.domain.gaming.model.GameType.LEAGUE_OF_LEGENDS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_FIFA
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_FORTNITE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_GAME_LEAGUEOFLEGENDS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_STATION_CONSOLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GAMING_STATION_PC
import com.sixflags.kmp.core.utils.StringResolver

fun GameType.asLabel(stringResolver: StringResolver): String {
    val (gameNameId, stationTypeId) = when (this) {
        FIFA -> GAMING_GAME_FIFA to GAMING_STATION_CONSOLE
        FORTNITE -> GAMING_GAME_FORTNITE to GAMING_STATION_PC
        LEAGUE_OF_LEGENDS -> GAMING_GAME_LEAGUEOFLEGENDS to GAMING_STATION_PC
    }
    return "${stringResolver.resolve(gameNameId)} - ${stringResolver.resolve(stationTypeId)}"
}
