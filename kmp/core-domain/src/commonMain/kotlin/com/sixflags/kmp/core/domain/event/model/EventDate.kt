package com.sixflags.kmp.core.domain.event.model

import com.soywiz.klock.DateTime

data class EventDate constructor(
    val start: DateTime,
    val end: DateTime,
)
