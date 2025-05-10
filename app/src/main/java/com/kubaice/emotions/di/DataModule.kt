package com.kubaice.emotions.di

import com.kubaice.emotions.data.repository.CalendarRepositoryImpl
import com.kubaice.emotions.data.repository.EmotionRepositoryImpl
import com.kubaice.emotions.data.repository.StatsRepositoryImpl
import com.kubaice.emotions.data.repository.UserRepositoryImpl
import com.kubaice.emotions.domain.CalendarRepository
import com.kubaice.emotions.domain.EmotionRepository
import com.kubaice.emotions.domain.StatsRepository
import com.kubaice.emotions.domain.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

    @Singleton
    @Binds
    fun bindUserRepository(
        impl: UserRepositoryImpl,
    ): UserRepository

    @Singleton
    @Binds
    fun bindEmotionRepository(
        impl: EmotionRepositoryImpl,
    ): EmotionRepository

    @Singleton
    @Binds
    fun bindStatsRepository(
        impl: StatsRepositoryImpl,
    ): StatsRepository

    @Singleton
    @Binds
    fun bindCalendarRepository(
        impl: CalendarRepositoryImpl,
    ): CalendarRepository
}
