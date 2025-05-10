package com.kubaice.emotions.di

import android.content.Context
import androidx.room.Room
import com.kubaice.emotions.data.db.AppDatabase
import com.kubaice.emotions.data.db.emotion.EmotionDao
import com.kubaice.emotions.data.db.user.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "emotions_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    fun provideEmotionDao(database: AppDatabase): EmotionDao = database.emotionDao()
}
