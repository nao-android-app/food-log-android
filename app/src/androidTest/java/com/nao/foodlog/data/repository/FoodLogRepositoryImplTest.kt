package com.nao.foodlog.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nao.foodlog.data.local.AppDatabase
import com.nao.foodlog.testutil.createFoodLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@Suppress("NonAsciiCharacters")
@RunWith(AndroidJUnit4::class)
class FoodLogRepositoryImplTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: FoodLogRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()

        repository = FoodLogRepositoryImpl(database.foodLogDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun update_既存の記録を更新できる() = runTest {
        repository.insert(createFoodLog())

        val original = repository.getAll().first().single()
        val updated = original.copy(
            storeName = "新しい店舗",
            normalizedStoreName = "新シイ店舗",
            rating = 5
        )

        val updatedCount = repository.update(updated)
        val result = repository.getById(original.id).first()

        assertEquals(1, updatedCount)
        assertEquals(updated, result)
        assertEquals(original.id, result?.id)
    }

    @Test
    fun update_存在しないIDの場合_0を返す() = runTest {
        val updatedCount = repository.update(
            createFoodLog(id = 999L)
        )

        assertEquals(0, updatedCount)
    }
}
