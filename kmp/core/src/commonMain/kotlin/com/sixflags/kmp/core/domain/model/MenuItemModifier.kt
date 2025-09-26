package com.sixflags.kmp.core.domain.model

data class MenuItemModifier(
    val modifierType: ModifierType,
    val id: String,
    val categoryId: String,
)

const val MODIFIER_ID_DIVIDER = "||"
