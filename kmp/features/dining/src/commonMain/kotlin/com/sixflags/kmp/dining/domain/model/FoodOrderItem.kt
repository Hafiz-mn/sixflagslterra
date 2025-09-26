package com.sixflags.kmp.dining.domain.model

data class FoodOrderItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val modifiers: List<String>,
    val itemPrice: Double,
)
