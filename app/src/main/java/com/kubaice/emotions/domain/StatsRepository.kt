package com.kubaice.emotions.domain

import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun getAvailablePeriods(): Flow<List<StatsPeriod>>
    fun getEmotionStats(period: StatsPeriod): Flow<Map<String, Int>>
}
