package com.example.bakersfever.data.order

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert
    suspend fun insertOrder(orderDetails: OrderDetails)

    @Insert
    suspend fun insertOrderItem(orderItems: List<OrderItem>)

    @Insert
    suspend fun insertLatestOrderID(orderIdentification: OrderIdentification)

    @Update
    suspend fun updateOrder(orderDetails: OrderDetails)

    @Update
    suspend fun updateLatestOrderID(orderIdentification: OrderIdentification)

    @Query("SELECT * FROM orderID")
    suspend fun getLatestOrderID(): OrderIdentification

    @Transaction
    @Query("SELECT * FROM orders")
    fun getAllOrderWithItemsStream(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE userPhoneNumber = :userPhoneNumber")
    fun getOrderWithItemsByuserPhoneNumber(userPhoneNumber: String): Flow<List<OrderWithItems>>

}