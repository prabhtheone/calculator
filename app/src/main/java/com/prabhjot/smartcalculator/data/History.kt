package com.prabhjot.smartcalculator.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * One saved calculation. Entries are only ever inserted; the single
 * delete path is [HistoryDao.clearAll], which the UI calls exclusively
 * after the user presses AC and confirms the dialog.
 */
@Entity(tableName = "calculation_history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val timestampMillis: Long
)

@Dao
interface HistoryDao {
    /** Newest first, complete history, never truncated. */
    @Query("SELECT * FROM calculation_history ORDER BY id DESC")
    fun observeAll(): Flow<List<HistoryEntry>>

    @Query("SELECT * FROM calculation_history ORDER BY id DESC")
    suspend fun getAll(): List<HistoryEntry>

    @Insert
    suspend fun insert(entry: HistoryEntry): Long

    /** Only called after AC + explicit user confirmation. */
    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM calculation_history")
    suspend fun count(): Int
}

@Database(entities = [HistoryEntry::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "smart-calculator.db"
            ).build().also { instance = it }
        }
    }
}

/** Repository boundary so history rules are testable with a fake. */
interface HistoryRepository {
    fun observeHistory(): Flow<List<HistoryEntry>>
    suspend fun add(expression: String, result: String)
    /** Explicit user-confirmed clear only (AC dialog). */
    suspend fun clearAllConfirmed()
}

class RoomHistoryRepository(private val dao: HistoryDao) : HistoryRepository {
    override fun observeHistory(): Flow<List<HistoryEntry>> = dao.observeAll()

    override suspend fun add(expression: String, result: String) {
        dao.insert(
            HistoryEntry(
                expression = expression,
                result = result,
                timestampMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun clearAllConfirmed() = dao.clearAll()
}
