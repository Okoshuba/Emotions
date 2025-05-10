package com.kubaice.emotions.domain

import com.kubaice.emotions.data.db.user.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUser(): UserEntity?
    suspend fun saveUser(user: UserEntity)
    suspend fun isOnboardingCompleted(): Boolean
}
