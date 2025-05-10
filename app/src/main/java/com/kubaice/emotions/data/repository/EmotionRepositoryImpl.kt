package com.kubaice.emotions.data.repository

import android.util.Log
import com.kubaice.emotions.data.db.emotion.EmotionDao
import com.kubaice.emotions.data.db.emotion.EmotionEntity
import com.kubaice.emotions.domain.EmotionRepository
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject

class EmotionRepositoryImpl @Inject constructor(
    private val emotionDao: EmotionDao
) : EmotionRepository {

    override suspend fun addEmotion(emotion: EmotionEntity) {
        Log.d(TAG, "addEmotion() called with: emotion = $emotion")
        emotionDao.insertEmotion(emotion)
    }

    override fun getAllEmotions(): Flow<List<EmotionEntity>> {
        Log.d(TAG, "getAllEmotions() called")
        return emotionDao.getAllEmotions()
    }

    override fun getEmotionsForDay(timestamp: Long): Flow<List<EmotionEntity>> {
        Log.d(TAG, "getEmotionsForDay() called with: timestamp = $timestamp")
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis
        
        Log.d(TAG, "getEmotionsForDay: startOfDay = $startOfDay, endOfDay = $endOfDay")
        return emotionDao.getEmotionsForDay(startOfDay, endOfDay)
    }
    
    companion object {
        private const val TAG = "EmotionRepositoryImpl"
    }
}
