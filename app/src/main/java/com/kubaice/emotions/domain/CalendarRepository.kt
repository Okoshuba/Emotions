package com.kubaice.emotions.domain

import com.kubaice.emotions.data.db.emotion.EmotionEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

interface CalendarRepository {
    fun getEmotionsByMonth(date: Calendar): Flow<Map<Int, EmotionEntity>>
    fun getEmotionsForDay(date: Calendar): Flow<List<EmotionEntity>>
}
