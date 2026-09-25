package com.nao.foodlog.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nao.foodlog.data.local.entity.FoodLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@Suppress("NonAsciiCharacters")
@RunWith(AndroidJUnit4::class)
class FoodLogDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: FoodLogDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()

        dao = database.foodLogDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun search_検索条件に一致する店舗情報を訪問日順に返す() = runTest {
        dao.insert(
            FoodLog(
                storeName = "カフェ青空",
                normalizedStoreName = "カフェ青空",
                visitDate = 1L,
                rating = 4,
                memo = ""
            )
        )
        dao.insert(
            FoodLog(
                storeName = "喫茶こもれび",
                normalizedStoreName = "喫茶こもれび",
                visitDate = 2L,
                rating = 3,
                memo = ""
            )
        )

        val result = dao.search("青空").first()

        assertEquals(1, result.size)
        assertEquals("カフェ青空", result.first().storeName)
    }

    @Test
    fun search_一致する店舗情報がない場合は空のリストを返す() = runTest {
        dao.insert(
            FoodLog(
                storeName = "喫茶こもれび",
                normalizedStoreName = "喫茶こもれび",
                visitDate = 1L,
                rating = 4,
                memo = ""
            )
        )

        val result = dao.search("ラーメン").first()

        assertEquals(emptyList<FoodLog>(), result)
    }

    @Test
    fun search_検索条件が空の場合は全ての店舗情報を訪問日順に返す() = runTest {
        dao.insert(
            FoodLog(
                storeName = "カフェ青空",
                normalizedStoreName = "カフェ青空",
                visitDate = 1L,
                rating = 4,
                memo = ""
            )
        )
        dao.insert(
            FoodLog(
                storeName = "喫茶こもれび",
                normalizedStoreName = "喫茶こもれび",
                visitDate = 2L,
                rating = 3,
                memo = ""
            )
        )

        val result = dao.search("").first()

        assertEquals(2, result.size)
    }
}
