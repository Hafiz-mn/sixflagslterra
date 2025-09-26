package com.sixflags.android.navigation.graphs

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import com.sixflags.android.navigation.graphs.SavedRootDestinationId.AWAY_FROM_PARK
import com.sixflags.android.navigation.graphs.SavedRootDestinationId.NONE
import com.sixflags.android.navigation.graphs.SavedRootDestinationId.ONBOARDING
import com.sixflags.android.navigation.graphs.SavedRootDestinationId.PARK_HOME
import com.sixflags.android.navigation.graphs.SavedRootDestinationId.SPLASH
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.None
import com.sixflags.kmp.core.ui.model.RootDestination.Onboarding
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestination.Splash

object RootDestinationSaver : Saver<RootDestination, String> {

    override fun restore(value: String): RootDestination {
        return when (value) {
            SPLASH -> Splash
            AWAY_FROM_PARK -> AwayFromPark
            PARK_HOME -> ParkHome(0) // We arent interested in the park ID here
            ONBOARDING -> Onboarding
            else -> None
        }
    }

    override fun SaverScope.save(value: RootDestination): String {
        return when (value) {
            AwayFromPark -> AWAY_FROM_PARK
            None -> NONE
            Onboarding -> ONBOARDING
            is ParkHome -> PARK_HOME
            Splash -> SPLASH
        }
    }
}

private object SavedRootDestinationId {
    const val SPLASH = "splash"
    const val AWAY_FROM_PARK = "away_from_park"
    const val PARK_HOME = "park_home"
    const val ONBOARDING = "onboarding"
    const val NONE = "none"
}
