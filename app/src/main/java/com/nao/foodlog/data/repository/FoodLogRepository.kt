package com.nao.foodlog.data.repository

import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

interface FoodLogRepository {
    suspend fun insert(foodLog: FoodLog)

    fun search(query: String): Flow<List<FoodLog>>

    fun getAll(): Flow<List<FoodLog>>

    fun getById(id: Long): Flow<FoodLog?>

    suspend fun delete(id: Long): Int

    suspend fun update(foodLog: FoodLog): Int
}
