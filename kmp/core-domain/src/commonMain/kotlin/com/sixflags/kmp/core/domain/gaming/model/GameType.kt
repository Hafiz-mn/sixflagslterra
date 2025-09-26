package com.sixflags.kmp.core.domain.gaming.model

enum class GameType(val id: Int) {
    LEAGUE_OF_LEGENDS(id = 1),
    FORTNITE(id = 2),
    FIFA(id = 3),
    ;

    companion object {
        fun fromId(id: Int): GameType = values()
            .first { it.id == id }
    }
}
