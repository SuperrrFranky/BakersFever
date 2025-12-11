package com.example.bakersfever.data.user

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("User",Context.MODE_PRIVATE)
    private val _phoneFlow = MutableStateFlow(getData("phone","") ?: "")
    val phoneFlow: StateFlow<String> = _phoneFlow.asStateFlow()

    fun saveData(key: String, value: String){
        val editor = sharedPreferences.edit()
        editor.putString(key,value)
        editor.apply()
    }
    fun saveData(key: String,value: Int){
        val editor = sharedPreferences.edit()
        editor.putInt(key,value)
        editor.apply()
    }

    fun saveData(key: String,value: Boolean){
        val editor = sharedPreferences.edit()
        editor.putBoolean(key,value)
        editor.apply()
    }

    fun getData(key: String, defaultValue: String): String?{
        return sharedPreferences.getString(key,defaultValue)
    }

    fun getData(key: String, defaultValue: Boolean): Boolean?{
        return sharedPreferences.getBoolean(key,defaultValue)
    }

    fun clearLoginData() {
        sharedPreferences.edit().remove("phone").apply()
    }
}