package com.example.bakersfever.data.order

import androidx.room.Embedded
import androidx.room.Relation

data class OrderWithItems(
    @Embedded val orderDetails: OrderDetails = OrderDetails(),
    @Relation(
        parentColumn = "orderID",
        entityColumn = "orderId"
    )
    val orderItems: List<OrderItem> = emptyList()
)
