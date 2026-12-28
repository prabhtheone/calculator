package com.prabhjot.smartcalculator

import com.prabhjot.smartcalculator.engine.CalcResult
import com.prabhjot.smartcalculator.engine.CalculatorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private fun eval(expr: String, decimals: Int = 2): String =
        when (val r = CalculatorEngine.evaluate(expr)) {
            is CalcResult.Success -> CalculatorEngine.format(r.value, decimals)
            is CalcResult.Error -> "ERROR: ${r.message}"
        }

    // Spec TEST 1-6 (exact scenarios)
    @Test fun test1_addition() = assertEquals("100", eval("75 + 25"))
    @Test fun test2_continuousAddition() = assertEquals("125", eval("75 + 25 + 25"))
    @Test fun test3_multiplication() = assertEquals("1875", eval("75 × 25"))
    @Test fun test4_division() = assertEquals("50", eval("500 ÷ 10"))
    @Test fun test5_subtraction() = assertEquals("75", eval("100 − 25"))
    @Test fun test6_decimals() = assertEquals("20", eval("12.5 + 7.5"))

    // Spec TEST 13: division by zero
    @Test fun test13_divisionByZero() {
        val r = CalculatorEngine.evaluate("10 ÷ 0")
        assertTrue(r is CalcResult.Error)
        assertEquals("Cannot divide by zero", (r as CalcResult.Error).message)
    }

    // Spec TEST 14: decimal precision + large numbers
    @Test fun test14_decimalPrecisionAndLargeNumbers() {
        assertEquals("0.3", eval("0.1 + 0.2"))            // no float error
        assertEquals("0.33", eval("1 ÷ 3"))               // 2 decimal places
        assertEquals("0.3333", eval("1 ÷ 3", decimals = 4))
        assertEquals("9999999800000001", eval("99999999 × 99999999"))
        assertEquals("12345678901234567890", eval("12345678901234567890 + 0"))
        assertEquals("2.5", eval("10 ÷ 4"))
    }

    @Test fun precedenceAndBrackets() {
        assertEquals("14", eval("2 + 3 × 4"))       // × before +
        assertEquals("20", eval("(2 + 3) × 4"))     // brackets first
        assertEquals("10", eval("2 × (3 + 2)"))
        assertEquals("1", eval("10 − 3 × 3"))
        assertEquals("-5", eval("−5"))
        assertEquals("5", eval("−(2 − 7)"))
    }

    @Test fun percent() {
        assertEquals("0.5", eval("50%"))
        assertEquals("20", eval("200 × 10%"))
        assertEquals("0.25", eval("(10 + 15)%"))
    }

    @Test fun invalidExpressions() {
        assertTrue(CalculatorEngine.evaluate("") is CalcResult.Error)
        assertTrue(CalculatorEngine.evaluate("75 +") is CalcResult.Error)
        assertTrue(CalculatorEngine.evaluate("(75 + 25") is CalcResult.Error)
        assertTrue(CalculatorEngine.evaluate("1.2.3") is CalcResult.Error)
        assertTrue(CalculatorEngine.evaluate("× 5") is CalcResult.Error)
    }
}
