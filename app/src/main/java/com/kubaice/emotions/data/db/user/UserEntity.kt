package com.kubaice.emotions.data.db.user

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "username") val username: String,
    @ColumnInfo(name = "age") val age: Int? = null,
    @ColumnInfo(name = "gender") val gender: String? = null,
    @ColumnInfo(name = "zodiac_sign") val zodiacSign: String? = null,
    @ColumnInfo(name = "is_onboarding_completed") val isOnboardingCompleted: Boolean = false
)