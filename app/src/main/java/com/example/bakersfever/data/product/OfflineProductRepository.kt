package com.example.bakersfever.data.product

import kotlinx.coroutines.flow.Flow

class OfflineProductRepository(private val productDao: ProductDao) : ProductRepository {
    override fun getAllProductsStream(): Flow<List<Product>> = productDao.getAllProducts()

    override fun getProductsStream(productId : Int): Flow<Product> = productDao.getId(productId)

    override fun getCategoryStream(categoryName: String): Flow<List<String>> = productDao.getAllCategories()

    override fun getProductNameStream(productName: String): Flow<List<String>> = productDao.getProductName()

    override suspend fun updateItemDetailsVisibility(productId: Int, isVisible: Boolean) = productDao.updateItemDetailsVisibility(productId, isVisible)

    override suspend fun getProductImageUri(productId: Int): ByteArray? = productDao.getImageUri(productId)

    override suspend fun insertItem(product: Product) = productDao.insert(product)

    override suspend fun deleteItem(product: Product) = productDao.delete(product)

    override suspend fun updateItem(product: Product) = productDao.update(product)
}