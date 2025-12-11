package com.example.bakersfever.data


data class Cake (
    val productId : Int = 0,
    val categoryName : String,
    val productName : String,
    val productDetails : String,
    val priceGeneral: Double = 0.0,
    val priceLarge: Double = 0.0,
    val imageUri : ByteArray? = null,
    var isItemDetailsVisible : Boolean
)
