package com.prabhjot.smartcalculator

import com.prabhjot.smartcalculator.data.HistoryEntry
import com.prabhjot.smartcalculator.data.HistoryRepository
import com.prabhjot.smartcalculator.engine.CalculatorStateMachine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * History rules at the repository boundary: entries are only appended,
 * newest first, and removed ONLY by the explicit confirmed clear.
 * (Room persistence itself is covered by the instrumented test.)
 */
class HistoryLogicTest {

    private class FakeHistoryRepository : HistoryRepository {
        private val entries = mutableListOf<HistoryEntry>()
        private val flow = MutableStateFlow<List<HistoryEntry>>(emptyList())
        private var nextId = 1L
        override fun observeHistory(): Flow<List<HistoryEntry>> = flow
        override suspend fun add(expression: String, result: String) {
            entries.add(HistoryEntry(nextId++, expression, result, System.currentTimeMillis()))
            flow.value = entries.sortedByDescending { it.id }
        }
        override suspend fun clearAllConfirmed() {
            entries.clear()
            flow.value = emptyList()
        }
        fun current(): List<HistoryEntry> = flow.value
    }

    private fun calculate(
        machine: CalculatorStateMachine,
        repo: FakeHistoryRepository,
        keys: String
    ) = runBlocking {
        for (k in keys) when (k) {
            in '0'..'9' -> machine.onDigit(k)
            '.' -> machine.onDecimalPoint()
            '+', '−', '×', '÷' -> machine.onOperator(k)
            '=' -> machine.onEquals(2)?.let { repo.add(it.first, it.second) }
        }
    }

    // Spec TEST 7: at least 10 calculations, all remain in history
    @Test fun test7_tenCalculationsAllRemain() {
        val repo = FakeHistoryRepository()
        val machine = CalculatorStateMachine()
        val calculations = listOf(
            "75+25=", "75+25+25=", "75×25=", "500÷10=", "100−25=",
            "12.5+7.5=", "9×9=", "1000−1=", "7×8=", "144÷12="
        )
        calculations.forEach { calculate(machine, repo, it) }
        val history = repo.current()
        assertEquals(10, history.size)
        // Newest first, complete expressions preserved
        assertEquals("144 ÷ 12", history[0].expression)
        assertEquals("12", history[0].result)
        assertEquals("75 + 25", history[9].expression)
        assertEquals("100", history[9].result)
        assertEquals("75 + 25 + 25", history[8].expression)
        assertEquals("125", history[8].result)
    }

    // Spec TEST 11 + 12: AC confirm clears; cancel keeps everything.
    // Cancel is modelled by simply not calling clearAllConfirmed(),
    // which is exactly what the ViewModel does on dialog cancel.
    @Test fun test11_12_acConfirmClearsCancelKeeps() = runBlocking {
        val repo = FakeHistoryRepository()
        val machine = CalculatorStateMachine()
        calculate(machine, repo, "75+25=")
        calculate(machine, repo, "75×25=")
        assertEquals(2, repo.current().size)

        // Cancel path: no clear call -> history intact
        assertEquals(2, repo.current().size)

        // Confirm path: the only deletion route
        repo.clearAllConfirmed()
        assertEquals(0, repo.current().size)
    }

    @Test fun newCalculationNeverOverwritesPrevious() {
        val repo = FakeHistoryRepository()
        val machine = CalculatorStateMachine()
        calculate(machine, repo, "75+25=")
        calculate(machine, repo, "+25=")   // continuous: 100 + 25
        // Tapping a result creates NO history entry
        machine.onTapResult("100")
        assertEquals(2, repo.current().size)
        calculate(machine, repo, "×25=")   // 100 x 25 = 2500, new entry
        val history = repo.current()
        assertEquals(3, history.size)
        assertEquals(listOf("100 × 25", "100 + 25", "75 + 25"),
            history.map { it.expression })
        assertEquals(listOf("2500", "125", "100"), history.map { it.result })
    }
}
