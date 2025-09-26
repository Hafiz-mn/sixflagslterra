package com.sixflags.kmp.core.test

import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.utils.EventBus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class FakeEventBus(
    private val stream: MutableSharedFlow<Event>,
) : EventBus {

    override fun getEvents(): Flow<Event> = stream.asSharedFlow()

    override suspend fun sendEvent(event: Event) {
        stream.emit(event)
    }
}
