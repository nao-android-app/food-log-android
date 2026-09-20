package com.nao.foodlog.data.repository

import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

interface FoodLogRepository {
    suspend fun insert(foodLog: FoodLog)

    fun getAll(): Flow<List<FoodLog>>

    fun search(query: String): Flow<List<FoodLog>>
}
