package com.kubaice.emotions.data.repository

import android.util.Log
import com.kubaice.emotions.data.db.emotion.EmotionEntity
import com.kubaice.emotions.domain.CalendarRepository
import com.kubaice.emotions.domain.EmotionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class CalendarRepositoryImpl @Inject constructor(
    private val emotionRepository: EmotionRepository
) : CalendarRepository {

    override fun getEmotionsByMonth(date: Calendar): Flow<Map<Int, EmotionEntity>> {
        Log.d(TAG, "getEmotionsByMonth() called with: date = ${date.time}")
        return emotionRepository.getAllEmotions().map { allEmotions ->
            val calendar = Calendar.getInstance()
            allEmotions
                .filter {
                    calendar.timeInMillis = it.timestamp
                    calendar.get(Calendar.MONTH) == date.get(Calendar.MONTH) &&
                            calendar.get(Calendar.YEAR) == date.get(Calendar.YEAR)
                }
                .groupBy {
                    calendar.timeInMillis = it.timestamp
                    calendar.get(Calendar.DAY_OF_MONTH)
                }
                .mapValues { (_, dayEmotions) ->
                    dayEmotions.maxBy { it.intensity }
                }
        }
    }

    override fun getEmotionsForDay(date: Calendar): Flow<List<EmotionEntity>> {
        Log.d(TAG, "getEmotionsForDay() called with: date = ${date.time}")
        return emotionRepository.getAllEmotions().map { allEmotions ->
            val calendar = Calendar.getInstance()
            allEmotions.filter {
                calendar.timeInMillis = it.timestamp
                calendar.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
                        calendar.get(Calendar.MONTH) == date.get(Calendar.MONTH) &&
                        calendar.get(Calendar.DAY_OF_MONTH) == date.get(Calendar.DAY_OF_MONTH)
            }.sortedByDescending { it.timestamp }
        }
    }

    companion object {
        private const val TAG = "CalendarRepositoryImpl"
    }
}
