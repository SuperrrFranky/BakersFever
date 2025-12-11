package com.example.bakersfever.data

import android.content.Context
import com.example.bakersfever.data.cart.CartRepository
import com.example.bakersfever.data.cart.OfflineCartRepository
import com.example.bakersfever.data.order.OfflineOrderRepository
import com.example.bakersfever.data.order.OrderRepository
import com.example.bakersfever.data.product.OfflineProductRepository
import com.example.bakersfever.data.product.ProductRepository
import com.example.bakersfever.data.user.OfflineUserRepository
import com.example.bakersfever.data.user.UserRepository

interface AppContainer {
    val productRepository : ProductRepository
    val orderRepository : OrderRepository
    val userRepository : UserRepository
    val cartRepository : CartRepository
}
class AppDataContainer(private val context: Context) : AppContainer {
    override val productRepository : ProductRepository by lazy {
        OfflineProductRepository(AppDatabase.getDatabase(context).productDao())
    }

    override val orderRepository : OrderRepository by lazy {
        OfflineOrderRepository(AppDatabase.getDatabase(context).orderDao())
    }

    override val userRepository : UserRepository by lazy {
       OfflineUserRepository(AppDatabase.getDatabase(context).userDao())
    }

    override val cartRepository : CartRepository by lazy {
        OfflineCartRepository(AppDatabase.getDatabase(context).cartDao())
    }


}