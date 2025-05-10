package com.kubaice.emotions.domain

import com.kubaice.emotions.data.db.emotion.EmotionEntity
import kotlinx.coroutines.flow.Flow

interface EmotionRepository {
    suspend fun addEmotion(emotion: EmotionEntity)
    fun getAllEmotions(): Flow<List<EmotionEntity>>
    fun getEmotionsForDay(timestamp: Long): Flow<List<EmotionEntity>>
}
