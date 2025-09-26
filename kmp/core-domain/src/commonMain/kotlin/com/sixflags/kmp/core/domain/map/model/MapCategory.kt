package com.sixflags.kmp.core.domain.map.model

data class MapCategory(
    val id: Int,
    val name: String,
    val children: List<MapCategory>,
)
