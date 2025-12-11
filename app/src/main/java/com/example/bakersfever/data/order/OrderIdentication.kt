package com.example.bakersfever.data.order

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orderID")
data class OrderIdentification(
    @PrimaryKey(autoGenerate = false)
    val key: Int = 999,
    val latestOrderID: Int = 999
)