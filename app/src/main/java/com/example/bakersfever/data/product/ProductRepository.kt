package com.example.bakersfever.data.product

import kotlinx.coroutines.flow.Flow


/**
 * Repository that provides insert, update, delete, and retrieve of [Item] from a given data source.
 */
interface ProductRepository {
    /**
     * Retrieve all the items from the the given data source.
     */
    fun getAllProductsStream(): Flow<List<Product>>

    /**
     * Retrieve an item from the given data source that matches with the [productName].
     */
    fun getProductsStream(productId: Int): Flow<Product>

    fun getCategoryStream(categoryName: String): Flow<List<String>>

    fun getProductNameStream(productName: String): Flow<List<String>>

    suspend fun getProductImageUri(productId: Int): ByteArray?

    suspend fun updateItemDetailsVisibility(productId: Int, isVisible: Boolean)

    /**
     * Insert item in the data source
     */
    suspend fun insertItem(product: Product)

    /**
     * Delete item from the data source
     */
    suspend fun deleteItem(product: Product)

    /**
     * Update item in the data source
     */
    suspend fun updateItem(product: Product)
}