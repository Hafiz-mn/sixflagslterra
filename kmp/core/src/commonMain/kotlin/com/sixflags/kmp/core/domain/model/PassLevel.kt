package com.sixflags.kmp.core.domain.model

/**
 * Sixflags have 3 primary pass levels -  [GOLD] | [PLATINUM] | [DIAMOND], however at
 * different times throughout the year other pass types can be generated (such as seasonal
 * passes etc...). Here we have defined [OTHER] as a catch all for any other pass type that
 * we do not know of, in order to allow for new pass types without the requirement of a new build.
 */
enum class PassLevel {
    GOLD,
    PLATINUM,
    DIAMOND,
    OTHER,
    SPEEDY,
    DINING,
    FRIGHT_FEST,
    SILVER,
    PRESTIGE,
    MEMBERSHIP_GOLD,
    MEMBERSHIP_PRESTIGE,
    LEGACY,
}
