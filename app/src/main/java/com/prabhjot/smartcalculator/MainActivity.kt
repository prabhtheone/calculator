package com.prabhjot.smartcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prabhjot.smartcalculator.ui.AcConfirmationDialog
import com.prabhjot.smartcalculator.ui.CalculatorScreen
import com.prabhjot.smartcalculator.ui.CalculatorViewModel
import com.prabhjot.smartcalculator.ui.HistoryScreen
import com.prabhjot.smartcalculator.ui.Screen
import com.prabhjot.smartcalculator.ui.SettingsScreen
import com.prabhjot.smartcalculator.ui.SmartCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CalculatorViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            val screen by viewModel.screen.collectAsState()
            val expression by viewModel.expression.collectAsState()
            val preview by viewModel.preview.collectAsState()
            val error by viewModel.error.collectAsState()
            val justEvaluated by viewModel.justEvaluated.collectAsState()
            val steps by viewModel.steps.collectAsState()
            val history by viewModel.history.collectAsState()
            val showAc by viewModel.showAcConfirmation.collectAsState()
            val message by viewModel.message.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(message) {
                message?.let {
                    snackbarHostState.showSnackbar(it)
                    viewModel.consumeMessage()
                }
            }

            BackHandler(enabled = screen != Screen.CALCULATOR) {
                viewModel.navigate(Screen.CALCULATOR)
            }

            SmartCalculatorTheme(theme = settings.theme, fontScale = settings.fontSize.scale) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background
                    ) { padding ->
                        Box(
                            modifier = Modifier.fillMaxSize()
                                .padding(padding)
                                .safeDrawingPadding()
                        ) {
                            when (screen) {
                                Screen.CALCULATOR -> CalculatorScreen(
                                    viewModel, settings, expression, preview, error, justEvaluated, steps
                                )
                                Screen.HISTORY -> HistoryScreen(viewModel, settings, history)
                                Screen.SETTINGS -> SettingsScreen(viewModel, settings)
                            }
                        }
                    }
                    if (showAc) {
                        AcConfirmationDialog(
                            onConfirm = { viewModel.onAcConfirmed() },
                            onCancel = { viewModel.onAcCancelled() }
                        )
                    }
                }
            }
        }
    }
}
