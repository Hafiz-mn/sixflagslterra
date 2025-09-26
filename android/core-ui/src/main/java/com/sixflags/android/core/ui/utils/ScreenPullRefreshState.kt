package com.sixflags.android.core.ui.utils

enum class PullRefreshScreen {
    MY_PASSES,
    RESTAURANT_LIST,
    RESTAURANT_MENU,
    RIDE_LIST,
    RIDE_DETAILS,
}

/**
 * Singleton class to track if a particular [PullRefreshScreen] has already displayed the
 * indicator. This is to enable the ability to just show this pill once per screen per app
 * instance.
 */
object PullRefreshScreenStateProvider {

    private val shownScreens = mutableListOf<PullRefreshScreen>()

    fun addScreen(screen: PullRefreshScreen) {
        shownScreens.add(screen)
    }

    fun hasDisplayed(screen: PullRefreshScreen) = shownScreens.contains(screen)
}
