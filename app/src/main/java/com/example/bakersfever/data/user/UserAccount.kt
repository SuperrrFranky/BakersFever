package com.example.bakersfever.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class UserAccount(
    @PrimaryKey(autoGenerate = false)
    val phone : String,

    val username : String,
    val password : String,
    val isAdmin : Boolean,
    var point : Int,
    var voucher: List<String>,
)

