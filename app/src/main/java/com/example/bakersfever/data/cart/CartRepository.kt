package com.example.bakersfever.data.cart

import kotlinx.coroutines.flow.Flow


interface CartRepository {
    suspend fun insertCart(cart: List<Cart>)

    suspend fun deleteCart(cart: List<Cart>)

    suspend fun updateCart(cart: List<Cart>)

    suspend fun getAllCarts(): Flow<List<Cart>>

    suspend fun clearCart()
}