package com.sixflags.kmp.core.ui.presentation.core.model

/**
 * A UI model class to represent snack/toast messages that should be rendered on the ui
 */
sealed class SnackState {

    /** A Simple alert that should be displayed with the [message] **/
    data class Alert(val message: String) : SnackState()

    /** A simple alert that should be displayed with [message] and an action to trigger [action] **/
    data class AlertWithAction(val message: String, val action: () -> Unit) : SnackState()

    /** No alert should be displayed **/
    data object None : SnackState()

    companion object {
        const val LENGTH_SHORT = 2_500L // 2.5 seconds
        const val LENGTH_LONG = 5_000L // 5 seconds
    }
}
