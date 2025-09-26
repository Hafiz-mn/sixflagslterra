package com.sixflags.kmp.core.ui.analytics.model

data class RestaurantSchema(
    val id: String,
    val name: String,
    val type: String,
    val hasDiningPass: Boolean,
    val hasMobileFoodOrdering: Boolean,
    val sponsor: String,
)
