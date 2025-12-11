package com.example.bakersfever.data.order

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "orders")
data class OrderDetails(
    @PrimaryKey(autoGenerate = false)
    val orderID: Int = 999,
    val orderStatus: String = "Pending",
    val orderDate: Date = Date(),
    val pickupDate: Date = Date(),
    val paymentMethod: String = "",
    val totalPaid: Float = 0f,
    val userPhoneNumber: String = ""
)

