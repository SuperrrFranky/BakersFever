package com.example.bakersfever.data.user

import kotlinx.coroutines.flow.Flow


class OfflineUserRepository(private val userDao: UserDao) : UserRepository {

    override fun getUser(phone: String): Flow<UserAccount> {
        return userDao.getUser(phone)
    }

    override fun loginUser(phone: String): Flow<UserAccount> {
        return userDao.loginUser(phone)
    }

    override suspend fun addUser(user : UserAccount){
        userDao.addUser(user)
    }

    override suspend fun updateUserPoints(phone: String, points: Int) {
        userDao.updateUserPoints(phone, points)
    }

    override suspend fun updateUserVoucher(phone: String,voucher: List<String>) {
        userDao.updateUserVoucher(phone,voucher)
    }

    override suspend fun deleteUser(phone: String) {
        userDao.delete(phone)
    }
}