package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.domain.gaming.model.GameType

enum class GameTypeUiModel(val id: Int) {
    LEAGUE_OF_LEGENDS(id = GameType.LEAGUE_OF_LEGENDS.id),
    FORTNITE(id = GameType.FORTNITE.id),
    FIFA(id = GameType.FIFA.id),
}
