package com.prabhjot.smartcalculator

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.prabhjot.smartcalculator.data.AppDatabase
import com.prabhjot.smartcalculator.data.HistoryEntry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Instrumented Room test (needs a device/emulator):
 * history survives database close + reopen, i.e. app restart / phone restart.
 * Spec TEST 8 + TEST 9.
 */
@RunWith(AndroidJUnit4::class)
class HistoryPersistenceTest {

    @Test
    fun historySurvivesCloseAndReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dbFile = File(context.getDatabasePath("test-history.db").path)
        dbFile.delete()

        fun open(): AppDatabase = Room.databaseBuilder(
            context, AppDatabase::class.java, "test-history.db"
        ).build()

        var db = open()
        repeat(10) { i ->
            db.historyDao().insert(
                HistoryEntry(expression = "$i + $i", result = "${i * 2}",
                    timestampMillis = System.currentTimeMillis())
            )
        }
        assertEquals(10, db.historyDao().count())
        db.close()

        // Simulate closing/reopening the app (and phone restart: file persists)
        db = open()
        val all = db.historyDao().getAll()
        assertEquals(10, all.size)
        assertEquals("9 + 9", all.first().expression) // newest first
        assertEquals("0 + 0", all.last().expression)

        db.historyDao().clearAll()
        assertEquals(0, db.historyDao().count())
        db.close()
        dbFile.delete()
    }
}
