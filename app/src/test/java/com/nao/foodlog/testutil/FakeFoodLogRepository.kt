package com.nao.foodlog.testutil

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeFoodLogRepository : FoodLogRepository {
    private val foodLogs = MutableStateFlow<List<FoodLog>>(emptyList())

    var shouldFailOnInsert = false

    override suspend fun insert(foodLog: FoodLog) {
        if (shouldFailOnInsert) {
            throw IllegalStateException()
        }

        foodLogs.value += foodLog.copy(
            id = (foodLogs.value.size + 1).toLong()
        )
    }

    override fun getAll(): Flow<List<FoodLog>> = foodLogs

    override fun search(query: String): Flow<List<FoodLog>> =
        foodLogs.map { foodLogs ->
            if (query.isEmpty()) {
                foodLogs
            } else {
                foodLogs.filter {
                    it.normalizedStoreName.contains(
                        other = query,
                        ignoreCase = true
                    )
                }
            }
        }

    fun setFoodLogs(foodLogs: List<FoodLog>) {
        this.foodLogs.value = foodLogs
    }

    fun getFoodLogs(): List<FoodLog> = foodLogs.value
}
