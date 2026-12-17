package com.nao.foodlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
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
        WHERE normalizedStoreName LIKE '%' || :query || '%'
        ORDER BY visitDate DESC
        """
    )
    fun search(query: String): Flow<List<FoodLog>>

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
        WHERE id = :id
        LIMIT 1
        """
    )
    fun getById(id: Long): Flow<FoodLog?>

    @Query(
        """
        DELETE FROM food_logs
        WHERE id = :id
        """
    )
    suspend fun deleteById(id: Long): Int

    @Update
    suspend fun update(foodLog: FoodLog): Int
}
