package com.example.bakersfever.data.cart

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carts")
data class Cart(
    @PrimaryKey(autoGenerate = true)
    var cartId: Int = 0,
    var selectedCakeList: List<SelectedCake> = emptyList()
)

data class SelectedCake(
    val cakeID: Int = 0,
    val cakeName: String,
    val imageResource: ByteArray,
    val price: Double = 0.0,
    val qty: Int = 0,
    val cakeSize: String = ""
)

fun SelectedCake.getBitMap(): Bitmap? {
    return BitmapFactory.decodeByteArray(imageResource, 0, imageResource!!.size)
}