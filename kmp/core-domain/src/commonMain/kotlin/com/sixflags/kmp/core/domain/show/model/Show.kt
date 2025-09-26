package com.sixflags.kmp.core.domain.show.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location
import com.soywiz.klock.DateTime

data class Show(
    val id: Int,
    val name: String,
    val description: String?,
    val longDescription: String?,
    val locationInPark: String?,
    val location: Location?,
    val thumbnailUrl: String,
    val imageUrl: String,
    val startTimes: List<DateTime>,
    val type: ShowType,
    val isFeatured: Boolean,
    val sponsor: Sponsor?,
)
