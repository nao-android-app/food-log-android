package com.nao.foodlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nao.foodlog.data.local.entity.FoodLog

@Database(
    entities = [
        FoodLog::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "food_log.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
