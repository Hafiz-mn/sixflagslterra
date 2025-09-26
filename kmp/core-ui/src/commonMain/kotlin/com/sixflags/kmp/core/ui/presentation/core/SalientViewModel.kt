package com.sixflags.kmp.core.ui.presentation.core

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.core.utils.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class SalientViewModel<VS : ViewState, VA : ViewAction> : KoinComponent {

    protected val dispatcherProvider by inject<DispatcherProvider>()
    private val viewModelScope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcherProvider.main())

    private val viewState: MutableStateFlow<VS> by lazy { MutableStateFlow(initialState()) }
    val state: StateFlow<VS> = viewState.asStateFlow()

    protected val currentState: VS
        get() = viewState.value

    protected abstract fun initialState(): VS

    abstract fun onViewAction(action: VA)

    protected fun launchScope(
        block: suspend CoroutineScope.() -> Unit,
    ) = viewModelScope.launch(context = dispatcherProvider.main(), block = block)

    protected fun updateState(transform: (VS) -> VS) {
        viewState.update(transform)
    }

    open fun onCleared() {
        viewModelScope.cancel("${this::class.simpleName} has been destroyed")
    }
}
