package com.example.bakersfever.data.order

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orderItem")
data class OrderItem(
    @PrimaryKey(autoGenerate = true)
    val orderItemId: Int = 0,
    val orderId: Int,
    val cakeName: String,
    val qty: Int
)
