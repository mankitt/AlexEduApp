package com.example.alexeduapp.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "practice_attempts")
data class PracticeAttempt(
    @PrimaryKey val id: String,
    val difficulty: String,
    val correct: Int,
    val total: Int,
    val completedAt: Long
)

@Dao
interface PracticeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(attempt: PracticeAttempt)

    @Query("SELECT * FROM practice_attempts ORDER BY completedAt DESC, id DESC")
    fun observeAll(): Flow<List<PracticeAttempt>>

    @Query("DELETE FROM practice_attempts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM practice_attempts")
    suspend fun clear()
}
