package com.sixflags.kmp.core.utils

import com.sixflags.kmp.core.model.Event
import kotlinx.coroutines.channels.BufferOverflow.SUSPEND
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filterIsInstance

interface EventBus {

    fun getEvents(): Flow<Event>

    suspend fun sendEvent(event: Event)
}

internal class EventBusImpl : EventBus {

    private val events = MutableSharedFlow<Event>(replay = 0, onBufferOverflow = SUSPEND)

    override fun getEvents(): Flow<Event> = events.asSharedFlow()

    override suspend fun sendEvent(event: Event) {
        events.emit(event)
    }
}

inline fun <reified T> EventBus.getFilteredEvents(): Flow<T> = getEvents().filterIsInstance()
