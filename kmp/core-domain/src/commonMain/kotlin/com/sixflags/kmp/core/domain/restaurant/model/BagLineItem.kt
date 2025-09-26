package com.sixflags.kmp.core.domain.restaurant.model

/**
 * @param lineId The UUID of the line item in the database.
 * @param itemId The UUID of the product item from the VenueNext catalog.
 * @param modifierIds A list of modifiers which are applied to the item (includes options/extras/ingredients combined)
 */
data class BagLineItem(
    val lineId: String,
    val itemId: String,
    val quantity: Int,
    val modifierIds: List<String>,
    val subTotal: Double,
)
