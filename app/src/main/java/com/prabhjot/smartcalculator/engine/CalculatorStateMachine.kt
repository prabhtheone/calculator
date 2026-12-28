package com.prabhjot.smartcalculator.engine

/** One completed calculation shown in the continuous workspace. */
data class CalcStep(val expression: String, val result: String)

/**
 * Pure (UI-free) state machine for the continuous calculation workspace.
 *
 * Completed calculations stay visible as [steps] on the same screen.
 * After `75 + 25 = 100`, pressing `+ 25 =` continues automatically from
 * the latest result: a new step `100 + 25 = 125` is added below, and the
 * first step remains visible. Tapping any displayed result selects that
 * exact value as the starting operand for the next calculation; tapping
 * is optional, never compulsory, and never creates a history entry.
 * History clearing is only possible through the confirmed AC action.
 */
class CalculatorStateMachine {

    var expression: String = ""
        private set

    private val _steps = mutableListOf<CalcStep>()
    val steps: List<CalcStep> get() = _steps.toList()

    /** True right after "=" was pressed and a step was saved. */
    var justEvaluated: Boolean = false
        private set

    /** True when the current expression is a tapped/selected result. */
    var resultSelected: Boolean = false
        private set

    var lastResult: String? = null
        private set

    var errorMessage: String? = null
        private set

    private val operators = setOf('+', '−', '×', '÷')

    /** Restore workspace steps from saved history (oldest first). */
    fun loadSteps(saved: List<CalcStep>) {
        if (_steps.isNotEmpty() || expression.isNotEmpty()) return
        _steps.addAll(saved)
        lastResult = saved.lastOrNull()?.result
        justEvaluated = saved.isNotEmpty()
    }

    fun onDigit(digit: Char) {
        errorMessage = null
        if (justEvaluated || resultSelected) {
            // Fresh number; completed steps stay visible above.
            expression = digit.toString()
            justEvaluated = false
            resultSelected = false
            return
        }
        val currentNumber = currentNumberToken()
        expression = if (currentNumber == "0") {
            expression.dropLast(1) + digit
        } else {
            expression + digit
        }
    }

    fun onDecimalPoint() {
        errorMessage = null
        if (justEvaluated || resultSelected) {
            expression = "0."
            justEvaluated = false
            resultSelected = false
            return
        }
        val currentNumber = currentNumberToken()
        when {
            currentNumber.contains('.') -> Unit
            currentNumber.isEmpty() -> expression += "0."
            else -> expression += "."
        }
    }

    fun onOperator(operator: Char) {
        errorMessage = null
        val op = if (operator == '-') '−' else operator
        if (expression.isEmpty()) {
            // Continue automatically from the latest result.
            val base = lastResult
            expression = when {
                base != null -> "$base $op "
                op == '−' -> "−"
                else -> return
            }
            justEvaluated = false
            resultSelected = false
            return
        }
        justEvaluated = false
        resultSelected = false
        val trimmed = expression.trimEnd()
        val last = trimmed.lastOrNull()
        expression = when {
            last == null -> trimmed
            last in operators -> trimmed.dropLast(1).trimEnd() + " " + op + " "
            last == '(' && op != '−' -> trimmed
            else -> "$trimmed $op "
        }
    }

    fun onOpenBracket() {
        errorMessage = null
        if (justEvaluated || resultSelected) {
            expression = "("
            justEvaluated = false
            resultSelected = false
            return
        }
        val last = expression.trimEnd().lastOrNull()
        expression = when {
            last == null || last in operators || last == '(' -> expression + "("
            else -> "$expression × ("
        }
    }

    fun onCloseBracket() {
        errorMessage = null
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        val last = expression.trimEnd().lastOrNull()
        if (open > close && last != null && (last.isDigit() || last == ')' || last == '%')) {
            expression += ")"
            justEvaluated = false
            resultSelected = false
        }
    }

    fun onPercent() {
        errorMessage = null
        val last = expression.trimEnd().lastOrNull()
        if (last != null && (last.isDigit() || last == ')')) {
            expression = expression.trimEnd() + "%"
            justEvaluated = false
            resultSelected = false
        }
    }

    /**
     * A displayed result was tapped: select that exact value as the
     * starting operand. No operation is executed and no history entry
     * is created; previous steps stay visible.
     */
    fun onTapResult(value: String) {
        errorMessage = null
        expression = value
        justEvaluated = false
        resultSelected = true
    }

    /** DEL: remove only the last entered character/token. */
    fun onDelete() {
        errorMessage = null
        if (expression.isEmpty()) return
        justEvaluated = false
        resultSelected = false
        val trimmed = expression.trimEnd()
        expression = if (trimmed.lastOrNull() in operators) {
            trimmed.dropLast(1).trimEnd()
        } else {
            trimmed.dropLast(1)
        }
    }

    /**
     * "=" pressed. Adds a completed step to the workspace and returns
     * the (expression, formattedResult) pair to save to history, or null
     * when there is nothing new/valid to save. Pressing "=" twice never
     * creates a duplicate step or history entry.
     */
    fun onEquals(decimalPlaces: Int): Pair<String, String>? {
        if (expression.isBlank() || justEvaluated || resultSelected) return null
        val expr = expression.trim()
        return when (val result = CalculatorEngine.evaluate(expr)) {
            is CalcResult.Success -> {
                val formatted = CalculatorEngine.format(result.value, decimalPlaces)
                _steps.add(CalcStep(expr, formatted))
                lastResult = formatted
                expression = ""
                justEvaluated = true
                resultSelected = false
                errorMessage = null
                expr to formatted
            }
            is CalcResult.Error -> {
                errorMessage = result.message
                null
            }
        }
    }

    /** Live preview of the current expression, if it evaluates cleanly. */
    fun preview(decimalPlaces: Int): String? {
        if (expression.isBlank()) return lastResult
        return CalculatorEngine.formatResult(expression.trim(), decimalPlaces)
    }

    /** Reopen a saved expression for further calculation. */
    fun loadExpression(saved: String) {
        expression = saved
        justEvaluated = false
        resultSelected = false
        errorMessage = null
    }

    /** Clears current input and workspace steps. History clearing is separate. */
    fun clearCurrent() {
        expression = ""
        _steps.clear()
        justEvaluated = false
        resultSelected = false
        lastResult = null
        errorMessage = null
    }

    private fun currentNumberToken(): String {
        val trimmed = expression.trimEnd()
        var i = trimmed.length - 1
        while (i >= 0 && (trimmed[i].isDigit() || trimmed[i] == '.')) i--
        return trimmed.substring(i + 1)
    }
}
