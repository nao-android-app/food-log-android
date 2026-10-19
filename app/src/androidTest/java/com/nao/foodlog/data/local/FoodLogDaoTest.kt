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
            createFoodLog(
                storeName = "カフェ青空",
                visitDate = 1L
            )
        )
        dao.insert(
            createFoodLog(
                storeName = "木漏れ日カフェ",
                visitDate = 3L
            )
        )
        dao.insert(
            createFoodLog(
                storeName = "古民家カフェ橘",
                visitDate = 2L
            )
        )

        val result = dao.search("カフェ").first()

        assertEquals(3, result.size)
        assertEquals("木漏れ日カフェ", result[0].storeName)
        assertEquals("古民家カフェ橘", result[1].storeName)
        assertEquals("カフェ青空", result[2].storeName)
    }

    @Test
    fun search_一致する店舗情報がない場合は空のリストを返す() = runTest {
        dao.insert(
            createFoodLog(
                storeName = "喫茶こもれび"
            )
        )

        val result = dao.search("ラーメン").first()

        assertEquals(emptyList<FoodLog>(), result)
    }

    @Test
    fun search_検索条件が空の場合は全ての店舗情報を訪問日順に返す() = runTest {
        dao.insert(
            createFoodLog(
                storeName = "カフェ青空",
                visitDate = 1L
            )
        )
        dao.insert(
            createFoodLog(
                storeName = "喫茶こもれび",
                visitDate = 2L
            )
        )

        val result = dao.search("").first()

        assertEquals(2, result.size)
        assertEquals("喫茶こもれび", result[0].storeName)
        assertEquals("カフェ青空", result[1].storeName)
    }

    @Test
    fun search_正規化された店舗名を検索できる() = runTest {
        dao.insert(
            createFoodLog(
                storeName = "かふぇ青空",
                normalizedStoreName = "カフェ青空"
            )
        )

        val result = dao.search("カフェ").first()

        assertEquals(1, result.size)
        assertEquals("かふぇ青空", result.first().storeName)
    }


    @Test
    fun insert_カテゴリ未設定の場合はnullで保存される() = runTest {
        dao.insert(
            createFoodLog(
                storeName = "カフェ青空"
            )
        )

        val result = dao.getAll().first()

        assertEquals(1, result.size)
        assertEquals(null, result.single().category)
    }

    @Test
    fun insert_カテゴリを設定した場合は設定値が保存される() = runTest {
        dao.insert(
            createFoodLog(
                storeName = "カフェ青空",
                category = "CAFE"
            )
        )

        val result = dao.getAll().first()

        assertEquals(1, result.size)
        assertEquals("CAFE", result.single().category)
    }


    private fun createFoodLog(
        storeName: String,
        normalizedStoreName: String = storeName,
        category: String? = null,
        visitDate: Long = 1L,
        rating: Int = 4,
        memo: String = ""
    ) = FoodLog(
        storeName = storeName,
        normalizedStoreName = normalizedStoreName,
        category = category,
        visitDate = visitDate,
        rating = rating,
        memo = memo
    )
}
