package com.nao.foodlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Insert
    suspend fun insert(foodLog: FoodLog)

    @Query(
        """
        SELECT *
        FROM food_logs
        ORDER BY visitDate DESC
        """
    )
    fun getAll(): Flow<List<FoodLog>>

    @Query(
        """
        SELECT *
        FROM food_logs
        WHERE normalizedStoreName  LIKE '%' || :query || '%'
        ORDER BY visitDate DESC
        """
    )
    fun search(query: String): Flow<List<FoodLog>>
}
