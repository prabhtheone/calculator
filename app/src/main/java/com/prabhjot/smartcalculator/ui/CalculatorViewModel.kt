package com.prabhjot.smartcalculator.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.prabhjot.smartcalculator.data.AppDatabase
import com.prabhjot.smartcalculator.data.AppSettings
import com.prabhjot.smartcalculator.data.AppTheme
import com.prabhjot.smartcalculator.data.FontSizeOption
import com.prabhjot.smartcalculator.data.HistoryEntry
import com.prabhjot.smartcalculator.data.HistoryRepository
import com.prabhjot.smartcalculator.data.RoomHistoryRepository
import com.prabhjot.smartcalculator.data.SettingsRepository
import com.prabhjot.smartcalculator.engine.CalcStep
import com.prabhjot.smartcalculator.engine.CalculatorStateMachine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class Screen { CALCULATOR, HISTORY, SETTINGS }

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val historyRepository: HistoryRepository =
        RoomHistoryRepository(AppDatabase.get(application).historyDao())
    private val settingsRepository = SettingsRepository(application)
    private val machine = CalculatorStateMachine()
    // Serializes history writes so an AC clear can never land after
    // (and delete) a calculation saved immediately afterwards.
    private val historyMutex = Mutex()

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val history: StateFlow<List<HistoryEntry>> = historyRepository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _screen = MutableStateFlow(Screen.CALCULATOR)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _preview = MutableStateFlow<String?>(null)
    val preview: StateFlow<String?> = _preview.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _steps = MutableStateFlow<List<CalcStep>>(emptyList())
    val steps: StateFlow<List<CalcStep>> = _steps.asStateFlow()

    private val _justEvaluated = MutableStateFlow(false)
    val justEvaluated: StateFlow<Boolean> = _justEvaluated.asStateFlow()

    private val _showAcConfirmation = MutableStateFlow(false)
    val showAcConfirmation: StateFlow<Boolean> = _showAcConfirmation.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        // Restore previous calculations into the workspace on reopen,
        // oldest first, so they stay visible and their results tappable.
        viewModelScope.launch {
            val saved = historyRepository.observeHistory()
            saved.collect { entries ->
                if (entries.isNotEmpty() && machine.steps.isEmpty() &&
                    machine.expression.isEmpty()
                ) {
                    machine.loadSteps(
                        entries.reversed().map { CalcStep(it.expression, it.result) }
                    )
                    sync()
                }
            }
        }
    }

    fun navigate(to: Screen) { _screen.value = to }
    fun consumeMessage() { _message.value = null }

    private fun sync() {
        _expression.value = machine.expression
        _preview.value = machine.preview(settings.value.decimalPlaces)
        _error.value = machine.errorMessage
        _justEvaluated.value = machine.justEvaluated
        _steps.value = machine.steps
    }

    fun onDigit(digit: Char) { machine.onDigit(digit); sync() }
    fun onDecimalPoint() { machine.onDecimalPoint(); sync() }
    fun onOperator(op: Char) { machine.onOperator(op); sync() }
    fun onOpenBracket() { machine.onOpenBracket(); sync() }
    fun onCloseBracket() { machine.onCloseBracket(); sync() }
    fun onPercent() { machine.onPercent(); sync() }
    fun onDelete() { machine.onDelete(); sync() }

    /** Tapping a displayed result selects it; no history entry is created. */
    fun onTapResult(value: String) { machine.onTapResult(value); sync() }

    fun onEquals() {
        val saved = machine.onEquals(settings.value.decimalPlaces)
        sync()
        if (saved != null) {
            viewModelScope.launch {
                historyMutex.withLock { historyRepository.add(saved.first, saved.second) }
            }
        }
    }

    /** AC pressed: only asks. Nothing is cleared yet. */
    fun onAcPressed() { _showAcConfirmation.value = true }

    /** Cancel: history and current expression stay exactly as they were. */
    fun onAcCancelled() { _showAcConfirmation.value = false }

    /** The ONLY path that clears saved history: AC + explicit confirm. */
    fun onAcConfirmed() {
        _showAcConfirmation.value = false
        machine.clearCurrent()
        sync()
        viewModelScope.launch {
            historyMutex.withLock { historyRepository.clearAllConfirmed() }
            _message.value = "History cleared"
        }
    }

    fun reopen(entry: HistoryEntry) {
        machine.loadExpression(entry.expression)
        sync()
        _screen.value = Screen.CALCULATOR
    }

    fun showMessage(text: String) { _message.value = text }

    // Settings
    fun setTheme(theme: AppTheme) = viewModelScope.launch { settingsRepository.setTheme(theme) }
    fun setFontSize(size: FontSizeOption) = viewModelScope.launch { settingsRepository.setFontSize(size) }
    fun setButtonSound(on: Boolean) = viewModelScope.launch { settingsRepository.setButtonSound(on) }
    fun setVibration(on: Boolean) = viewModelScope.launch { settingsRepository.setVibration(on) }
    fun setDecimalPlaces(places: Int) {
        viewModelScope.launch {
            settingsRepository.setDecimalPlaces(places)
            sync()
        }
    }
}
