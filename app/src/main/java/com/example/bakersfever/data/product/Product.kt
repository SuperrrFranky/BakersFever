package com.example.bakersfever.data.product

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val productId : Int = 0,
    val categoryName : String,
    val productName : String,
    val productDetails : String,
    val priceGeneral: Double = 0.0,
    val priceLarge: Double = 0.0,
    val imageUri : ByteArray? = null,
    var isItemDetailsVisible : Boolean
)