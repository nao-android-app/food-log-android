package com.nao.foodlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import com.nao.foodlog.data.local.entity.FoodLog

@Dao
interface FoodLogDao {
    @Insert
    suspend fun insert(
        foodLog: FoodLog
    )
}
