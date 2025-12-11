package com.example.bakersfever.data.voucher


import androidx.room.PrimaryKey

data class Voucher(
    @PrimaryKey(autoGenerate = false)
    val id : String,
    val name : String,
    val discount : Int,
    val point : Int,
)