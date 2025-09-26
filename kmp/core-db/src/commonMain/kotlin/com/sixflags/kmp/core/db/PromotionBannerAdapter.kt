package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter
import com.sixflags.kmp.core.db.dao.model.PromotionBannerDbModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PromotionBannerAdapter(
    private val json: Json,
) : ColumnAdapter<PromotionBannerDbModel, String> {
    override fun decode(databaseValue: String): PromotionBannerDbModel {
        return json.decodeFromString(databaseValue)
    }

    override fun encode(value: PromotionBannerDbModel): String {
        return json.encodeToString(value)
    }
}
