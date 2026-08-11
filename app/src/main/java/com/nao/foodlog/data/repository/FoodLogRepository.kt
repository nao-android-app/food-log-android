package com.nao.foodlog.data.repository

import com.nao.foodlog.data.local.FoodLogDao
import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

class FoodLogRepository(
    private val foodLogDao: FoodLogDao
) {
    suspend fun insert(foodLog: FoodLog) {
        foodLogDao.insert(foodLog)
    }

    fun getAll(): Flow<List<FoodLog>> =
        foodLogDao.getAll()

    fun search(query: String): Flow<List<FoodLog>> =
        foodLogDao.search(query)
}
