package com.prabhjot.smartcalculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Result of evaluating an expression. */
sealed interface CalcResult {
    data class Success(val value: BigDecimal) : CalcResult
    data class Error(val message: String) : CalcResult
}

/**
 * Decimal-arithmetic expression evaluator.
 *
 * Supports + - × ÷ % (postfix percent), brackets, unary minus and
 * standard operator precedence (× ÷ before + -). Uses [BigDecimal]
 * throughout so results like 0.1 + 0.2 are exactly 0.3.
 */
object CalculatorEngine {

    private val MC = MathContext(34, RoundingMode.HALF_UP)
    private const val DIVISION_SCALE = 20

    fun evaluate(expression: String): CalcResult {
        val cleaned = expression.replace(" ", "").replace(',', '.')
        if (cleaned.isEmpty()) return CalcResult.Error("Enter a calculation")
        return try {
            val parser = Parser(cleaned)
            val value = parser.parseExpression()
            if (!parser.atEnd()) throw CalcException("Invalid expression")
            CalcResult.Success(value)
        } catch (e: CalcException) {
            CalcResult.Error(e.message ?: "Invalid expression")
        } catch (e: ArithmeticException) {
            CalcResult.Error("Cannot divide by zero")
        }
    }

    /** Formats a value honouring the user's decimal-places setting. */
    fun format(value: BigDecimal, decimalPlaces: Int): String {
        val scaled = if (value.scale() > decimalPlaces) {
            value.setScale(decimalPlaces, RoundingMode.HALF_UP)
        } else value
        val plain = scaled.stripTrailingZeros().toPlainString()
        return if (plain == "-0") "0" else plain
    }

    fun formatResult(expression: String, decimalPlaces: Int): String? =
        when (val r = evaluate(expression)) {
            is CalcResult.Success -> format(r.value, decimalPlaces)
            is CalcResult.Error -> null
        }

    private class CalcException(message: String) : Exception(message)

    private class Parser(private val input: String) {
        private var pos = 0

        fun atEnd(): Boolean = pos >= input.length
        private fun peek(): Char? = input.getOrNull(pos)
        private fun next(): Char? = input.getOrNull(pos++)

        fun parseExpression(): BigDecimal {
            var value = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { next(); value = value.add(parseTerm(), MC) }
                    '-', '−' -> { next(); value = value.subtract(parseTerm(), MC) }
                    else -> return value
                }
            }
        }

        private fun parseTerm(): BigDecimal {
            var value = parseFactor()
            while (true) {
                when (peek()) {
                    '×', '*' -> { next(); value = value.multiply(parseFactor(), MC) }
                    '÷', '/' -> {
                        next()
                        val divisor = parseFactor()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
                            throw CalcException("Cannot divide by zero")
                        }
                        value = value.divide(divisor, DIVISION_SCALE, RoundingMode.HALF_UP)
                    }
                    else -> return value
                }
            }
        }

        private fun parseFactor(): BigDecimal {
            var value = parseUnary()
            while (peek() == '%') {
                next()
                value = value.divide(BigDecimal(100), DIVISION_SCALE, RoundingMode.HALF_UP)
            }
            return value
        }

        private fun parseUnary(): BigDecimal {
            return when (peek()) {
                '-', '−' -> { next(); parseUnary().negate() }
                '+' -> { next(); parseUnary() }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): BigDecimal {
            return when (val c = peek()) {
                '(' -> {
                    next()
                    val value = parseExpression()
                    if (next() != ')') throw CalcException("Missing closing bracket")
                    value
                }
                null -> throw CalcException("Invalid expression")
                else -> {
                    if (c.isDigit() || c == '.') parseNumber()
                    else throw CalcException("Invalid expression")
                }
            }
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var dots = 0
            while (true) {
                val c = peek() ?: break
                if (c.isDigit()) pos++
                else if (c == '.') { dots++; pos++ }
                else break
            }
            val text = input.substring(start, pos)
            if (dots > 1 || text == ".") throw CalcException("Invalid number")
            return try {
                BigDecimal(text)
            } catch (e: NumberFormatException) {
                throw CalcException("Invalid number")
            }
        }
    }
}
