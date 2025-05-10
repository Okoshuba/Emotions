package com.kubaice.emotions.data.repository

import com.kubaice.emotions.domain.EmotionRepository
import com.kubaice.emotions.domain.StatsPeriod
import com.kubaice.emotions.domain.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject

class StatsRepositoryImpl @Inject constructor(
    private val emotionRepository: EmotionRepository
) : StatsRepository {

    override fun getAvailablePeriods(): Flow<List<StatsPeriod>> {
        return emotionRepository.getAllEmotions().map { emotions ->
            if (emotions.isEmpty()) return@map emptyList()

            val calendar = Calendar.getInstance()
            val uniqueDaysCount = emotions.map {
                calendar.timeInMillis = it.timestamp
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }.toSet().size

            val periods = mutableListOf(StatsPeriod.DAY)
            if (uniqueDaysCount >= 2) periods.add(StatsPeriod.WEEK)
            if (uniqueDaysCount >= 8) periods.add(StatsPeriod.MONTH)
            if (uniqueDaysCount >= 31) periods.add(StatsPeriod.YEAR)
            
            periods
        }.distinctUntilChanged()
    }

    override fun getEmotionStats(period: StatsPeriod): Flow<Map<String, Int>> {
        return emotionRepository.getAllEmotions().map { emotions ->
            val startTime = getStartTimeForPeriod(period)
            emotions.filter { it.timestamp >= startTime }
                .groupBy { it.emotionType }
                .mapValues { entry -> entry.value.sumOf { it.intensity } }
        }
    }

    private fun getStartTimeForPeriod(period: StatsPeriod): Long {
        val calendar = Calendar.getInstance()
        when (period) {
            StatsPeriod.DAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
            StatsPeriod.WEEK -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
            }
            StatsPeriod.MONTH -> {
                calendar.add(Calendar.MONTH, -1)
            }
            StatsPeriod.YEAR -> {
                calendar.add(Calendar.YEAR, -1)
            }
        }
        return calendar.timeInMillis
    }
}
