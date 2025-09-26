package com.sixflags.kmp.core.domain.event.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class EventPreview(
    val id: Int,
    val isFeatured: Boolean,
    val name: String,
    val description: String?,
    val thumbnailUrl: String, // 1:1 Image URL
    val imageUrl: String, // 9:16 Image URL
    val eventUrl: String?,
    val location: Location?,
    val date: EventDate?,
    val isGamingHouse: Boolean,
    val sponsor: Sponsor?,
)
