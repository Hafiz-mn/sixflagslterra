package com.sixflags.android.core.ui.core

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class NavigationScrollHandler(
    private val scope: CoroutineScope,
) {

    private val scrollFlow = MutableSharedFlow<Unit>()
    val observeScrollEvents = scrollFlow.asSharedFlow()

    fun emit() {
        scope.launch {
            scrollFlow.emit(Unit)
        }
    }
}

val LocalNavigationScrollHandler = staticCompositionLocalOf<NavigationScrollHandler> {
    error("No instance of [NavigationScrollHandler] has been provided.")
}
