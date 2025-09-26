package com.sixflags.kmp.core.ui.presentation.core.model

/**
 * A UI model class to represent dialog messages that should be rendered on the ui
 */
sealed class DialogState {

    /** A Simple alert that should be displayed with the [message] **/
    data class Message(val message: String) : DialogState()

    /** A simple alert that should be displayed with [message] and an action to trigger [action] **/
    data class MessageWithActions(
        val title: String,
        val message: String,
        val primaryAction: () -> Unit,
        val secondaryAction: () -> Unit,
    ) : DialogState()

    /** No alert should be displayed **/
    data object None : DialogState()
}
