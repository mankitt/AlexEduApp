package com.example.alexeduapp.database

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class PracticeMigrationTest {
    @Test
    fun deletingOneScorePreservesOtherScores() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = database.practiceDao()
            val first = PracticeAttempt("first", "STARTER", 3, 5, 100)
            val second = first.copy(id = "second", completedAt = 200)
            dao.insert(first)
            dao.insert(second)

            dao.delete(first.id)
            dao.delete(first.id)

            assertEquals(listOf(second), dao.observeAll().first())
        } finally {
            database.close()
        }
    }

    @Test
    fun migrationKeepsUsersAndRoundWritesSurviveReopening() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-${UUID.randomUUID()}"
        try {
            context.openOrCreateDatabase(name, 0, null).use { legacy ->
                legacy.execSQL(
                    """
                    CREATE TABLE users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        username TEXT NOT NULL,
                        level TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        duration INTEGER NOT NULL,
                        date INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                legacy.execSQL("INSERT INTO users VALUES (1, 'Demo', '1', 0, 0, 123)")
                legacy.version = 1
            }

            val attempt = PracticeAttempt("round", "STARTER", 3, 5, 100)
            fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_1_2).build()

            val migrated = open()
            try {
                assertEquals("Demo", migrated.appDao().getAllUsers().first().single().username)
                assertTrue(migrated.practiceDao().observeAll().first().isEmpty())
                migrated.practiceDao().insert(attempt)
                migrated.practiceDao().insert(attempt.copy(correct = 5))
            } finally {
                migrated.close()
            }

            val reopened = open()
            try {
                assertEquals(listOf(attempt), reopened.practiceDao().observeAll().first())
                reopened.practiceDao().clear()
                assertTrue(reopened.practiceDao().observeAll().first().isEmpty())
                assertEquals("Demo", reopened.appDao().getAllUsers().first().single().username)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }
}
