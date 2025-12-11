package com.example.bakersfever.data.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addUser(user: UserAccount)

    @Update
    suspend fun update(user: UserAccount)

    @Query("DELETE FROM user_table where phone = :phone ")
    suspend fun delete(phone: String)

    @Query("SELECT * FROM user_table WHERE phone = :phone")
    fun getUser(phone: String): Flow<UserAccount>

    @Query("SELECT * FROM user_table WHERE phone = :phone")
    fun loginUser(phone: String): Flow<UserAccount>

    @Query("UPDATE user_table SET point = :points WHERE phone = :phone")
    suspend fun updateUserPoints(phone: String, points: Int)

    @Query("UPDATE user_table SET voucher = :voucher WHERE phone = :phone")
    suspend fun updateUserVoucher(phone: String,voucher: List<String>)
}