package com.sixflags.kmp.core.db

import app.cash.sqldelight.ColumnAdapter
import com.sixflags.kmp.core.db.dao.model.ParkHoursDbModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ParkHoursAdapter(
    private val json: Json,
) : ColumnAdapter<List<ParkHoursDbModel>, String> {

    override fun decode(databaseValue: String): List<ParkHoursDbModel> {
        return json.decodeFromString(databaseValue)
    }

    override fun encode(value: List<ParkHoursDbModel>): String {
        return json.encodeToString(value)
    }
}
