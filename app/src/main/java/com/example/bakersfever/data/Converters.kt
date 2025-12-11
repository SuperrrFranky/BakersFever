package com.example.bakersfever.data

import androidx.room.TypeConverter
import com.example.bakersfever.data.cart.SelectedCake
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    @TypeConverter
    fun fromString(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }
    @TypeConverter
    fun fromList(list: List<String>): String {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun fromSelectedCakeList(selectedCakeList: List<SelectedCake>): String {
        val gson = Gson()
        return gson.toJson(selectedCakeList)
    }

    @TypeConverter
    fun toSelectedCakeList(selectedCakeListString: String): List<SelectedCake> {
        val gson = Gson()
        val type = object : TypeToken<List<SelectedCake>>() {}.type
        return gson.fromJson(selectedCakeListString, type)
    }
}