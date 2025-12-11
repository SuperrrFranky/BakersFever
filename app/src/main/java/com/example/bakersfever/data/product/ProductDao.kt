package com.example.bakersfever.data.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(product: Product)

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("SELECT * FROM products ")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(product: Product)

    @Query("SELECT * FROM products WHERE productId = :productId")
    fun getId(productId: Int): Flow<Product>

    @Query("SELECT DISTINCT categoryName FROM products")
    fun getAllCategories(): Flow<List<String>>

    @Query("SELECT imageUri FROM products WHERE productId = :productId")
    fun getImageUri(productId: Int): ByteArray?
    @Query("SELECT DISTINCT productName FROM products")
    fun getProductName(): Flow<List<String>>

    @Query("UPDATE products SET isItemDetailsVisible = :isVisible WHERE productId = :productId")
    suspend fun updateItemDetailsVisibility(productId: Int, isVisible: Boolean)
}