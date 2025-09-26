package com.sixflags.kmp.core.domain.show.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.soywiz.klock.DateTime

data class ShowPreview(
    val id: Int,
    val name: String,
    val description: String?,
    val locationInPark: String?,
    val portraitImageUrl: String,
    val landscapeImageUrl: String,
    val startTimes: List<DateTime>,
    val type: ShowType,
    val isFeatured: Boolean,
    val sponsor: Sponsor?,
)
