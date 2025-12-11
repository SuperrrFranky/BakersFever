package com.example.bakersfever.data.order

import kotlinx.coroutines.flow.Flow

class OfflineOrderRepository(private val orderDao: OrderDao): OrderRepository {
    override suspend fun insertOrder(orderDetails: OrderDetails) = orderDao.insertOrder(orderDetails)

    override suspend fun insertOrderItem(orderItems: List<OrderItem>) = orderDao.insertOrderItem(orderItems)

    override suspend fun insertLatestOrderID(orderIdentification: OrderIdentification) = orderDao.insertLatestOrderID(orderIdentification)

    override suspend fun updateOrder(orderDetails: OrderDetails) = orderDao.updateOrder(orderDetails)

    override suspend fun updateLatestOrderID(orderIdentification: OrderIdentification) = orderDao.updateLatestOrderID(orderIdentification)

    override suspend fun getLatestOrderID(): OrderIdentification = orderDao.getLatestOrderID()

    override fun getAllOrderWithItemsStream(): Flow<List<OrderWithItems>> = orderDao.getAllOrderWithItemsStream()

    override fun getOrderWithItemsByuserPhoneNumber(userPhoneNumber: String): Flow<List<OrderWithItems>> = orderDao.getOrderWithItemsByuserPhoneNumber(userPhoneNumber)

}