package com.nao.foodlog.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@Suppress("NonAsciiCharacters")
@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private lateinit var openHelper: SupportSQLiteOpenHelper

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        openHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(1) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL(
                                """
                                CREATE TABLE IF NOT EXISTS food_logs (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                    storeName TEXT NOT NULL,
                                    normalizedStoreName TEXT NOT NULL,
                                    visitDate INTEGER NOT NULL,
                                    rating INTEGER NOT NULL,
                                    memo TEXT NOT NULL
                                )
                                """.trimIndent()
                            )
                        }

                        override fun onUpgrade(
                            db: SupportSQLiteDatabase,
                            oldVersion: Int,
                            newVersion: Int
                        ) {
                            // このテストではバージョン1のDBを作成するため使用しない
                        }
                    }
                )
                .build()
        )
    }

    @After
    fun tearDown() {
        openHelper.close()
    }

    @Test
    fun migrate_1から2へ移行すると既存データを保持しカテゴリはnullになる() {
        val db = openHelper.writableDatabase

        // バージョン1のDBに既存データを登録する
        db.execSQL(
            """
            INSERT INTO food_logs (
                id,
                storeName,
                normalizedStoreName,
                visitDate,
                rating,
                memo
            ) VALUES (
                1,
                'カフェ青空',
                'カフェ青空',
                123456789,
                4,
                '窓際の席がよかった'
            )
            """.trimIndent()
        )

        // バージョン1から2へのMigrationを適用する
        AppDatabase.MIGRATION_1_2.migrate(db)

        // 既存データが保持され、categoryがnullであることを確認する
        db.query(
            """
            SELECT
                id,
                storeName,
                normalizedStoreName,
                visitDate,
                rating,
                memo,
                category
            FROM food_logs
            WHERE id = 1
            """.trimIndent()
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())

            assertEquals(1L, cursor.getLong(0))
            assertEquals("カフェ青空", cursor.getString(1))
            assertEquals("カフェ青空", cursor.getString(2))
            assertEquals(123456789L, cursor.getLong(3))
            assertEquals(4, cursor.getInt(4))
            assertEquals("窓際の席がよかった", cursor.getString(5))
            assertTrue(cursor.isNull(6))

            assertFalse(cursor.moveToNext())
        }
    }
}
