package com.nao.foodlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_logs")
data class FoodLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val storeName: String,
    val normalizedStoreName: String,
    val category: String? = null,
    val visitDate: Long,
    val rating: Int,
    val memo: String
)
