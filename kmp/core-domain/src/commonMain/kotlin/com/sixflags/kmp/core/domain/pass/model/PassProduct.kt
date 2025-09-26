package com.sixflags.kmp.core.domain.pass.model

import com.sixflags.kmp.core.domain.model.PassLevel

/**
 * Represents a purchasable product which the user can buy via e-commerce.
 */
data class PassProduct(
    val id: String,
    val title: String,
    val description: String,
    val benefits: List<ProductBenefit>,
    val pricing: ProductPricing,
    val passLevel: PassLevel,
    val accessoId: String,
    val purchaseUrl: String,
    val isAllParkPassport: Boolean,
)
