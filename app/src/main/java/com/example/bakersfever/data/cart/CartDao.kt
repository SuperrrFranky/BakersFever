package com.example.bakersfever.data.cart

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCart(cart: List<Cart>)

    @Update
    suspend fun updateCart(cart: List<Cart>)

    @Delete
    suspend fun deleteCart(cart: List<Cart>)

    @Query("SELECT * FROM carts ")
    fun getAllCarts(): Flow<List<Cart>>

    @Query("DELETE FROM carts")
    suspend fun deleteAllCarts()
}