package com.example.bakersfever.data.cart

import kotlinx.coroutines.flow.Flow


class OfflineCartRepository(private val cartDao: CartDao) : CartRepository {
    override suspend fun insertCart(cart: List<Cart>) = cartDao.insertCart(cart)

    override suspend fun deleteCart(cart: List<Cart>) = cartDao.deleteCart(cart)

    override suspend fun updateCart(cart: List<Cart>) = cartDao.updateCart(cart)

    override suspend fun getAllCarts(): Flow<List<Cart>> = cartDao.getAllCarts()

    override suspend fun clearCart() {
        cartDao.deleteAllCarts()
    }
}