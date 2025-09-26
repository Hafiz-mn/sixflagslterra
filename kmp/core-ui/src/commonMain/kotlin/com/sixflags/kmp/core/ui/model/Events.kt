package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.model.Event

data class RootDestinationChange(
    override val identifier: String? = null,
    val destination: RootDestination,
) : Event

object MenuItemUpdated : Event {
    override val identifier: String? = null
}

data class PassUpdated(
    override val identifier: String? = null,
    val folioId: String,
) : Event
