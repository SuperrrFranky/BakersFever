package com.example.bakersfever.data.user

import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUser(phone: String): Flow<UserAccount>

    suspend fun deleteUser(phone: String)

    fun loginUser(phone: String): Flow<UserAccount>

    suspend fun addUser(user : UserAccount)

    suspend fun updateUserPoints(phone: String, points: Int)

    suspend fun updateUserVoucher(phone: String,voucher: List<String>)
}