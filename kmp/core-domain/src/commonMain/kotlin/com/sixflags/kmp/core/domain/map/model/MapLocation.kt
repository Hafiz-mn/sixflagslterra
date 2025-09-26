package com.sixflags.kmp.core.domain.map.model

import com.sixflags.kmp.core.model.Location

data class MapLocation(
    val id: Int,
    val categoryId: Int,
    val name: String,
    val referenceId: String,
    val icon: String,
    val coordinates: Location,
)
