package com.sarotech.studyorganiser.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_checks", indices = [Index(value = ["studyDate", "taskKey"], unique = true)])
data class DailyCheck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studyDate: String,
    val taskKey: String,
    val title: String,
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_feedback")
data class DailyFeedback(
    @PrimaryKey val studyDate: String,
    val chemistryMcq: Int = 0,
    val gkMcq: Int = 0,
    val studyMinutes: Int = 0,
    val confidence: Int = 3,
    val notes: String = "",
    val submittedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_documents")
data class StudyDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val localPath: String,
    val category: String,
    val mimeType: String = "application/pdf",
    val isBundled: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

@Dao
interface StudyDao {
    @Query("SELECT * FROM daily_checks WHERE studyDate = :date ORDER BY id")
    fun checks(date: String): Flow<List<DailyCheck>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedChecks(items: List<DailyCheck>)

    @Update
    suspend fun updateCheck(item: DailyCheck)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFeedback(item: DailyFeedback)

    @Query("SELECT * FROM daily_feedback WHERE studyDate = :date")
    fun feedback(date: String): Flow<DailyFeedback?>

    @Query("SELECT * FROM daily_feedback ORDER BY studyDate DESC")
    fun allFeedback(): Flow<List<DailyFeedback>>

    @Query("SELECT COUNT(*) FROM daily_checks WHERE completed = 1")
    fun completedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM daily_checks")
    fun totalCount(): Flow<Int>
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM study_documents ORDER BY isBundled DESC, title")
    fun all(): Flow<List<StudyDocument>>

    @Query("SELECT * FROM study_documents WHERE localPath = :path LIMIT 1")
    suspend fun findByPath(path: String): StudyDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(item: StudyDocument)

    @Delete
    suspend fun delete(item: StudyDocument)
}

@Database(
    entities = [DailyCheck::class, DailyFeedback::class, StudyDocument::class],
    version = 1,
    exportSchema = false
)
abstract class StudyDb : RoomDatabase() {
    abstract fun studyDao(): StudyDao
    abstract fun documentDao(): DocumentDao

    companion object {
        @Volatile
        private var instance: StudyDb? = null

        fun get(context: Context): StudyDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                StudyDb::class.java,
                "study_organiser_complete.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
