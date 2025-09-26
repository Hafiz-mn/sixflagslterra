@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.model.ModifierType

object MenuItemModifierListAdapter : ColumnAdapter<List<MenuItemModifier>, String> {
    override fun decode(databaseValue: String): List<MenuItemModifier> {
        return databaseValue.split(",")
            .mapNotNull { string ->
                val parts = string.split(PROPERTY_DIVIDER)
                if (parts.count() == SPLIT_COUNT) {
                    MenuItemModifier(
                        id = parts[0],
                        modifierType = ModifierType.valueOf(parts[1]),
                        categoryId = parts[2],
                    )
                } else {
                    null
                }
            }
    }

    override fun encode(value: List<MenuItemModifier>): String {
        return value.joinToString(",") {
            "${it.id}$PROPERTY_DIVIDER${it.modifierType.name}$PROPERTY_DIVIDER${it.categoryId}"
        }
    }
}

private const val PROPERTY_DIVIDER = "//"
private const val SPLIT_COUNT = 3
