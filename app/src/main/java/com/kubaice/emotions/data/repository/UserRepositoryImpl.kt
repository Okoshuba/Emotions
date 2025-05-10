package com.kubaice.emotions.data.repository

import android.util.Log
import com.kubaice.emotions.data.db.user.UserDao
import com.kubaice.emotions.data.db.user.UserEntity
import com.kubaice.emotions.domain.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun getUser(): UserEntity? {
        Log.d(TAG, "getUser() called")
        val result = userDao.getUser()
        Log.d(TAG, "getUser() returned: $result")
        return result
    }

    override suspend fun saveUser(user: UserEntity) {
        Log.d(TAG, "saveUser() called with: user = $user")
        userDao.insertUser(user)
    }

    override suspend fun isOnboardingCompleted(): Boolean {
        Log.d(TAG, "isOnboardingCompleted() called")
        val completed = userDao.isOnboardingCompleted() ?: false
        Log.d(TAG, "isOnboardingCompleted() returned: $completed")
        return completed
    }

    companion object {
        private const val TAG = "UserRepositoryImpl"
    }
}
