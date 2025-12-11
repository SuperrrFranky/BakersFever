package com.example.bakersfever.data.order

import kotlinx.coroutines.flow.Flow


interface OrderRepository {
    suspend fun insertOrder(order: OrderDetails)

    suspend fun insertOrderItem(orderItems: List<OrderItem>)

    suspend fun insertLatestOrderID(orderIdentification: OrderIdentification)

    suspend fun updateOrder(orderDetails: OrderDetails)

    suspend fun updateLatestOrderID(orderIdentification: OrderIdentification)

    suspend fun getLatestOrderID(): OrderIdentification

    fun getAllOrderWithItemsStream(): Flow<List<OrderWithItems>>

    fun getOrderWithItemsByuserPhoneNumber(userPhoneNumber: String): Flow<List<OrderWithItems>>

}