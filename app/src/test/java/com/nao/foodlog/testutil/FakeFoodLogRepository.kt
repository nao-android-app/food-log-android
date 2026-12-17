package com.nao.foodlog.testutil

import com.nao.foodlog.data.local.entity.FoodLog
import com.nao.foodlog.data.repository.FoodLogRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeFoodLogRepository : FoodLogRepository {
    private val foodLogs = MutableStateFlow<List<FoodLog>>(emptyList())

    // 削除済みのIDを再利用しないよう、最後に採番したIDを保持する
    private var lastGeneratedId = 0L
    var shouldFailOnInsert = false
    var shouldFailOnGetById = false
    var shouldFailOnDelete = false
    var shouldFailOnUpdate = false

    // 削除処理の完了タイミングをテストから制御する
    var deleteGate: CompletableDeferred<Unit>? = null
    // 削除処理が呼び出された回数
    var deleteCallCount = 0
        private set

    // 保存処理の完了タイミングをテストから制御する
    var updateGate: CompletableDeferred<Unit>? = null

    // 保存処理が呼び出された回数
    var updateCallCount = 0
        private set

    override suspend fun insert(foodLog: FoodLog) {
        if (shouldFailOnInsert) {
            throw IllegalStateException()
        }

        // 既存データの最大IDと最後に採番したIDの大きい方に1を加える
        lastGeneratedId = maxOf(
            lastGeneratedId,
            foodLogs.value.maxOfOrNull { it.id } ?: 0L
        ) + 1L

        foodLogs.value += foodLog.copy(id = lastGeneratedId)
    }

    override fun search(query: String): Flow<List<FoodLog>> =
        foodLogs.map { foodLogs ->
            if (query.isEmpty()) {
                foodLogs
            } else {
                foodLogs.filter {
                    it.normalizedStoreName.contains(other = query)
                }
            }
        }

    override fun getAll(): Flow<List<FoodLog>> = foodLogs

    override fun getById(id: Long): Flow<FoodLog?> =
        if (shouldFailOnGetById) {
            flow {
                throw IllegalStateException()
            }
        } else {
            foodLogs.map { foodLogs ->
                foodLogs.firstOrNull { it.id == id }
            }
        }

    override suspend fun delete(id: Long): Int {
        deleteCallCount++

        deleteGate?.await()

        if (shouldFailOnDelete) {
            throw IllegalStateException()
        }

        val currentFoodLogs = foodLogs.value
        val updatedFoodLogs = currentFoodLogs.filterNot { it.id == id }

        val deletedCount = currentFoodLogs.size - updatedFoodLogs.size
        foodLogs.value = updatedFoodLogs

        return deletedCount
    }

    override suspend fun update(foodLog: FoodLog): Int {
        updateCallCount++

        updateGate?.await()
        if (shouldFailOnUpdate) {
            throw IllegalStateException()
        }

        val currentFoodLogs = foodLogs.value
        val index = currentFoodLogs.indexOfFirst { it.id == foodLog.id }

        if (index == -1) return 0

        foodLogs.value = currentFoodLogs.toMutableList().apply {
            this[index] = foodLog
        }

        return 1
    }

    fun setFoodLogs(foodLogs: List<FoodLog>) {
        this.foodLogs.value = foodLogs
        // テストデータに含まれる最大IDを記録し、以降の採番で重複しないようにする
        lastGeneratedId = maxOf(
            lastGeneratedId,
            foodLogs.maxOfOrNull { it.id } ?: 0L
        )
    }

    fun getFoodLogs(): List<FoodLog> = foodLogs.value
}
