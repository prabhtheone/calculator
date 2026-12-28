package com.prabhjot.smartcalculator

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.prabhjot.smartcalculator.data.AppDatabase
import com.prabhjot.smartcalculator.data.HistoryEntry
import com.prabhjot.smartcalculator.data.RoomHistoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Spec TEST 8 + TEST 9 on the JVM (Robolectric + real Room/SQLite file):
 * write history, close the database completely, reopen it from the same
 * file (what happens after app restart / phone restart) and verify
 * every entry is still there, newest first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomPersistenceRobolectricTest {

    @Test
    fun historySurvivesDatabaseCloseAndReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "robolectric-history-test.db"
        File(context.getDatabasePath(dbName).path).delete()

        fun open(): AppDatabase = Room.databaseBuilder(
            context, AppDatabase::class.java, dbName
        ).build()

        var db = open()
        val repo = RoomHistoryRepository(db.historyDao())
        repo.add("75 + 25", "100")
        repo.add("75 + 25 + 25", "125")
        repo.add("75 × 25", "1875")
        repeat(7) { i -> repo.add("$i + 1", "${i + 1}") }
        assertEquals(10, db.historyDao().count())
        db.close()

        // Reopen from disk: simulates closing/reopening the app.
        db = open()
        val reopened = RoomHistoryRepository(db.historyDao())
        val history = reopened.observeHistory().first()
        assertEquals(10, history.size)
        assertEquals("6 + 1", history.first().expression) // newest first
        assertEquals("75 + 25", history.last().expression)
        assertEquals("100", history.last().result)
        assertEquals("125", history[8].result)
        assertEquals("1875", history[7].result)

        // Only the explicit confirmed clear removes anything.
        reopened.clearAllConfirmed()
        assertEquals(0, db.historyDao().count())
        db.close()
    }

    @Test
    fun mainActivityLaunches() {
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.create().start().resume().get()
        assertEquals(false, activity.isFinishing)
        controller.pause().stop().destroy()
    }
}
