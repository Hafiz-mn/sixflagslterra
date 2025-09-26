package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
sealed class RootDestination {
    @ImmutableModel
    data object Splash : RootDestination()

    @ImmutableModel
    data object Onboarding : RootDestination()

    @ImmutableModel
    data object AwayFromPark : RootDestination()

    @ImmutableModel
    data class ParkHome(val parkId: Int) : RootDestination()

    @ImmutableModel
    data object None : RootDestination()
}
