package com.nao.foodlog.data.repository

import com.nao.foodlog.data.local.FoodLogDao
import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

class FoodLogRepositoryImpl(
    private val foodLogDao: FoodLogDao
) : FoodLogRepository {
    override suspend fun insert(foodLog: FoodLog) =
        foodLogDao.insert(foodLog)

    override fun getAll(): Flow<List<FoodLog>> =
        foodLogDao.getAll()

    override fun search(query: String): Flow<List<FoodLog>> =
        foodLogDao.search(query)

    override fun getById(id: Long): Flow<FoodLog?> =
        foodLogDao.getById(id)

    override suspend fun delete(id: Long): Int =
        foodLogDao.deleteById(id)

    override suspend fun update(foodLog: FoodLog): Int =
        foodLogDao.update(foodLog)
}
