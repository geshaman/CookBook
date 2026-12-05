package ru.pnzgu.cookbook.data.local.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.pnzgu.cookbook.data.Step

class Converters {
    private val json = Json

    @TypeConverter
    fun fromStrings(value: List<String>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toStrings(value: String): List<String> {
        return json.decodeFromString(value)
    }

    @TypeConverter
    fun fromSteps(value: List<Step>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toSteps(value: String): List<Step> {
        return json.decodeFromString(value)
    }
}