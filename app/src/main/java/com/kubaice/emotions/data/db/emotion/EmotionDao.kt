package com.kubaice.emotions.data.db.emotion

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmotionDao {
    @Insert
    suspend fun insertEmotion(emotion: EmotionEntity)

    @Query("SELECT * FROM emotions ORDER BY timestamp DESC")
    fun getAllEmotions(): Flow<List<EmotionEntity>>

    @Query("SELECT * FROM emotions WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay")
    fun getEmotionsForDay(startOfDay: Long, endOfDay: Long): Flow<List<EmotionEntity>>
}
