package com.example.embrya.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class EmbryaTypeConverters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String = Json.encodeToString(value.orEmpty())

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        // Prior versions stored symptom names separated by commas.
        if (!value.startsWith("[")) return value.split(",")
        return Json.decodeFromString<List<String>>(value)
    }
}
