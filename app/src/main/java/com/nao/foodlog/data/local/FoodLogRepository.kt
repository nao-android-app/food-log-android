package com.nao.foodlog.data.local

import com.nao.foodlog.data.local.entity.FoodLog

class FoodLogRepository(
    private val foodLogDao: FoodLogDao
) {
    suspend fun insert(
        foodLog: FoodLog
    ) {
        foodLogDao.insert(foodLog)
    }
}
