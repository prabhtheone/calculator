package com.prabhjot.smartcalculator

import com.prabhjot.smartcalculator.engine.CalculatorStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorStateMachineTest {

    private fun type(m: CalculatorStateMachine, keys: String) {
        for (k in keys) when (k) {
            in '0'..'9' -> m.onDigit(k)
            '.' -> m.onDecimalPoint()
            '+', '−', '×', '÷' -> m.onOperator(k)
            '(' -> m.onOpenBracket()
            ')' -> m.onCloseBracket()
            '%' -> m.onPercent()
            '=' -> m.onEquals(2)
            'D' -> m.onDelete()
            ' ' -> Unit
            else -> error("unknown key $k")
        }
    }

    // Mandatory 1+2: 75+25=100, continue without tapping +25 -> 100+25=125,
    // both steps remain visible in the workspace.
    @Test fun continuousWithoutTapping() {
        val m = CalculatorStateMachine()
        type(m, "75+25")
        assertEquals("75 + 25" to "100", m.onEquals(2))
        type(m, "+25")
        assertEquals("100 + 25", m.expression)
        assertEquals("100 + 25" to "125", m.onEquals(2))
        assertEquals(
            listOf("75 + 25" to "100", "100 + 25" to "125"),
            m.steps.map { it.expression to it.result }
        )
    }

    // Mandatory 3: tap result 100, then x 25 = 2500; original stays visible.
    @Test fun tapResultAndContinue() {
        val m = CalculatorStateMachine()
        type(m, "75+25=")
        m.onTapResult("100")
        assertEquals("100", m.expression)
        type(m, "×25")
        assertEquals("100 × 25", m.expression)
        assertEquals("100 × 25" to "2500", m.onEquals(2))
        assertEquals(2, m.steps.size)
        assertEquals("75 + 25", m.steps[0].expression)
    }

    // Mandatory 4+5+6: tap newest 125 x2=250; no-tap also continues from
    // latest; selecting an OLDER result reuses that exact value.
    @Test fun tapNewestNoTapAndOlderResult() {
        val m = CalculatorStateMachine()
        type(m, "75+25=")
        type(m, "+25=") // 100 + 25 = 125
        m.onTapResult("125")
        type(m, "×2")
        assertEquals("125 × 2" to "250", m.onEquals(2))

        val m2 = CalculatorStateMachine()
        type(m2, "75+25=")
        type(m2, "+25=") // 125
        type(m2, "×2")   // no tap: still continues from 125
        assertEquals("125 × 2", m2.expression)
        assertEquals("125 × 2" to "250", m2.onEquals(2))

        // Older result (100) selected after newer steps exist
        m2.onTapResult(m2.steps[0].result)
        type(m2, "+1")
        assertEquals("100 + 1" to "101", m2.onEquals(2))
        assertEquals(4, m2.steps.size) // all previous steps remain
    }

    @Test fun tapResultAloneCreatesNoStep() {
        val m = CalculatorStateMachine()
        type(m, "75+25=")
        m.onTapResult("100")
        assertEquals(1, m.steps.size)
        assertEquals(null, m.onEquals(2)) // "=" on bare selected result: no dup
        assertEquals(1, m.steps.size)
    }

    @Test fun newDigitAfterEqualsStartsFresh() {
        val m = CalculatorStateMachine()
        type(m, "75+25=")
        type(m, "9")
        assertEquals("9", m.expression)
    }

    @Test fun doubleEqualsDoesNotDuplicate() {
        val m = CalculatorStateMachine()
        type(m, "75+25")
        assertEquals("75 + 25" to "100", m.onEquals(2))
        assertNull(m.onEquals(2))
    }

    // Spec TEST 10: DEL removes only the last entered character
    @Test fun test10_deleteRemovesLastCharacterOnly() {
        val m = CalculatorStateMachine()
        type(m, "75+25")
        m.onDelete()
        assertEquals("75 + 2", m.expression)
        m.onDelete()
        assertEquals("75 +", m.expression.trim())
        m.onDelete() // removes the operator token
        assertEquals("75", m.expression)
        m.onDelete()
        assertEquals("7", m.expression)
    }

    @Test fun operatorReplacement() {
        val m = CalculatorStateMachine()
        type(m, "75+×25=")
        assertEquals("1875", m.lastResult)
    }

    @Test fun divisionByZeroShowsErrorAndSavesNothing() {
        val m = CalculatorStateMachine()
        type(m, "10÷0")
        assertNull(m.onEquals(2))
        assertEquals("Cannot divide by zero", m.errorMessage)
    }

    @Test fun reopenSavedExpression() {
        val m = CalculatorStateMachine()
        m.loadExpression("75 + 25")
        type(m, "+25")
        assertEquals("75 + 25 + 25" to "125", m.onEquals(2))
    }

    @Test fun leadingZeroAndDecimalRules() {
        val m = CalculatorStateMachine()
        type(m, "007")
        assertEquals("7", m.expression)
        val m2 = CalculatorStateMachine()
        type(m2, ".5+.5=")
        assertEquals("1", m2.lastResult)
        val m3 = CalculatorStateMachine()
        type(m3, "1..5")
        assertEquals("1.5", m3.expression)
    }
}
