package com.kubaice.emotions.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kubaice.emotions.data.db.user.UserDao
import com.kubaice.emotions.data.db.user.UserEntity
import com.kubaice.emotions.data.db.emotion.EmotionDao
import com.kubaice.emotions.data.db.emotion.EmotionEntity

@Database(entities = [UserEntity::class, EmotionEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun emotionDao(): EmotionDao
}
