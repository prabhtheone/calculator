package com.prabhjot.smartcalculator.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prabhjot.smartcalculator.data.AppSettings
import com.prabhjot.smartcalculator.data.AppTheme
import com.prabhjot.smartcalculator.data.FontSizeOption
import com.prabhjot.smartcalculator.data.HistoryEntry
import com.prabhjot.smartcalculator.engine.CalcStep
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Button sound + vibration feedback, honouring settings. */
class KeyFeedback(private val context: Context, private val settings: AppSettings) {
    private var tone: ToneGenerator? = null
    fun press() {
        if (settings.buttonSound) {
            runCatching {
                if (tone == null) tone = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
                tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
            }
        }
        if (settings.vibration) {
            runCatching {
                val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                        ?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION") vibrator?.vibrate(25)
                }
            }
        }
    }
    fun release() { tone?.release(); tone = null }
}

@Composable
fun rememberKeyFeedback(settings: AppSettings): KeyFeedback {
    val context = LocalContext.current
    val feedback = remember(settings.buttonSound, settings.vibration) {
        KeyFeedback(context, settings)
    }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}

private fun isDark(settings: AppSettings) = settings.theme == AppTheme.DARK

/** Subtle frosted-glass surface: translucent gradient + soft highlight border. */
private fun Modifier.glass(base: Color, shape: Shape): Modifier {
    val light = base.luminance() > 0.5f
    return this
        .shadow(if (light) 8.dp else 6.dp, shape, clip = false)
        .clip(shape)
        .background(
            Brush.verticalGradient(
                if (light) {
                    listOf(base.copy(alpha = 1f), base.copy(alpha = 0.88f))
                } else {
                    listOf(base.copy(alpha = 0.92f), base.copy(alpha = 0.78f))
                }
            )
        )
        .border(
            1.dp,
            if (light) Color(0xFF9AA0B4).copy(alpha = 0.55f)
            else CalcColors.EmeraldBright.copy(alpha = 0.22f),
            shape
        )
}

/** Press feedback: brief scale to 0.95 over ~120ms, smooth return. */
@Composable
private fun pressScale(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "pressScale"
    )
    return scale
}

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    settings: AppSettings,
    expression: String,
    preview: String?,
    error: String?,
    justEvaluated: Boolean,
    steps: List<CalcStep> = emptyList()
) {
    val feedback = rememberKeyFeedback(settings)
    val dark = isDark(settings)
    val numberBg = if (dark) CalcColors.DarkButton else CalcColors.LightButton
    val numberFg = if (dark) Color.White else Color(0xFF16161C)
    val scale = settings.fontSize.scale

    fun press(action: () -> Unit) { feedback.press(); action() }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Settings only, top-right. No heading/title (cleaner for elderly user).
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val settingsInteraction = remember { MutableInteractionSource() }
            val settingsScale = pressScale(settingsInteraction)
            IconButton(
                onClick = { press { viewModel.navigate(Screen.SETTINGS) } },
                interactionSource = settingsInteraction,
                modifier = Modifier.graphicsLayer {
                    scaleX = settingsScale; scaleY = settingsScale
                }
            ) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = "Settings",
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Continuous calculation workspace: previous steps stay visible
        // above, current calculation below, keypad underneath.
        Card(
            modifier = Modifier.fillMaxWidth()
                .height((LocalConfiguration.current.screenHeightDp - 625).coerceIn(160, 320).dp)
                .glass(
                    if (dark) Color(0xFF122019) else CalcColors.LightSurface,
                    RoundedCornerShape(24.dp)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                val listState = rememberLazyListState()
                LaunchedEffect(steps.size) {
                    if (steps.isNotEmpty()) {
                        listState.animateScrollToItem(0)
                    }
                }
                if (steps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            "Your calculations will stay here",
                            fontSize = (16 * scale).sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                            textAlign = TextAlign.End
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        contentPadding = PaddingValues(vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(steps.reversed()) { step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${step.expression} = ",
                                    fontSize = (24 * scale).sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(
                                    text = step.result,
                                    color = CalcColors.EmeraldBright,
                                    fontSize = (30 * scale).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            press { viewModel.onTapResult(step.result) }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .semantics {
                                            contentDescription =
                                                "Result ${step.result}, tap to reuse"
                                        }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                )
                // Current calculation / result area
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expression.ifEmpty {
                            if (justEvaluated) "" else "0"
                        },
                        fontSize = (30 * scale).sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    when {
                        error != null -> Text(
                            error,
                            color = CalcColors.Red,
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                        preview != null && expression.isNotEmpty() -> Text(
                            "= $preview",
                            color = CalcColors.EmeraldBright,
                            fontSize = (40 * scale).sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        justEvaluated && preview != null -> Text(
                            "= $preview",
                            color = CalcColors.EmeraldBright,
                            fontSize = (40 * scale).sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        else -> Text(
                            " ",
                            fontSize = (40 * scale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // History / DEL pills (separate from keypad, easy to find)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton(
                text = "History",
                icon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(28.dp)) },
                bg = numberBg, fg = numberFg, scale = scale,
                modifier = Modifier.weight(1f).height(62.dp)
            ) { press { viewModel.navigate(Screen.HISTORY) } }
            PillButton(
                text = "DEL",
                icon = { Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null, modifier = Modifier.size(28.dp)) },
                bg = numberBg, fg = numberFg, scale = scale,
                modifier = Modifier.weight(1f).height(62.dp)
            ) { press { viewModel.onDelete() } }
        }

        Spacer(Modifier.height(10.dp))

        // Keypad
        val rows: List<List<KeySpec>> = listOf(
            listOf(
                KeySpec("(") { viewModel.onOpenBracket() },
                KeySpec(")") { viewModel.onCloseBracket() },
                KeySpec("%") { viewModel.onPercent() },
                KeySpec("÷", operator = true) { viewModel.onOperator('÷') }
            ),
            listOf(
                KeySpec("7") { viewModel.onDigit('7') },
                KeySpec("8") { viewModel.onDigit('8') },
                KeySpec("9") { viewModel.onDigit('9') },
                KeySpec("×", operator = true) { viewModel.onOperator('×') }
            ),
            listOf(
                KeySpec("4") { viewModel.onDigit('4') },
                KeySpec("5") { viewModel.onDigit('5') },
                KeySpec("6") { viewModel.onDigit('6') },
                KeySpec("−", operator = true) { viewModel.onOperator('−') }
            ),
            listOf(
                KeySpec("1") { viewModel.onDigit('1') },
                KeySpec("2") { viewModel.onDigit('2') },
                KeySpec("3") { viewModel.onDigit('3') },
                KeySpec("+", operator = true) { viewModel.onOperator('+') }
            ),
            listOf(
                KeySpec("0") { viewModel.onDigit('0') },
                KeySpec(".") { viewModel.onDecimalPoint() },
                KeySpec("00") { viewModel.onDigit('0'); viewModel.onDigit('0') },
                KeySpec("=", operator = true) { viewModel.onEquals() }
            )
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { key ->
                    // Buttons consume their whole grid cell: full width and
                    // height with only a small uniform 8dp gap.
                    RoundKey(
                        text = key.label,
                        bg = if (key.operator) CalcColors.Emerald else numberBg,
                        fg = if (key.operator) Color.White else numberFg,
                        scale = scale,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .padding(vertical = 3.dp)
                    ) { press(key.action) }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Wide red AC — the only way to clear history, always confirmed.
        val acInteraction = remember { MutableInteractionSource() }
        val acScale = pressScale(acInteraction)
        Box(
            modifier = Modifier.fillMaxWidth().height(68.dp)
                .graphicsLayer { scaleX = acScale; scaleY = acScale }
                .glass(CalcColors.Red, RoundedCornerShape(34.dp))
                .clickable(
                    interactionSource = acInteraction,
                    indication = ripple(color = Color.White)
                ) { press { viewModel.onAcPressed() } }
                .semantics { contentDescription = "AC, clear all" },
            contentAlignment = Alignment.Center
        ) {
            Text("AC", color = Color.White, fontSize = (30 * scale).sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
    }
}

private data class KeySpec(val label: String, val operator: Boolean = false, val action: () -> Unit)

@Composable
private fun RoundKey(
    text: String,
    bg: Color,
    fg: Color,
    scale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScaleValue = pressScale(interaction)
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = pressScaleValue; scaleY = pressScaleValue }
            .glass(bg, RoundedCornerShape(percent = 50))
            .clickable(interactionSource = interaction, indication = ripple(color = CalcColors.EmeraldBright)) { onClick() }
            .semantics { contentDescription = text },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, color = fg,
            fontSize = ((if (text.length > 1) 36 else 42) * scale).sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PillButton(
    text: String,
    icon: @Composable () -> Unit,
    bg: Color,
    fg: Color,
    scale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressScaleValue = pressScale(interaction)
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = pressScaleValue; scaleY = pressScaleValue }
            .glass(bg, RoundedCornerShape(31.dp))
            .clickable(interactionSource = interaction, indication = ripple(color = CalcColors.EmeraldBright)) { onClick() }
            .semantics { contentDescription = text },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.size(8.dp))
        Text(text, color = fg, fontSize = (23 * scale).sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AcConfirmationDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Clear everything?") },
        text = {
            Text(
                "This will clear the current calculation and permanently delete " +
                    "all saved history. This cannot be undone."
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Clear All", color = CalcColors.Red, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        }
    )
}

private fun formatTimestamp(millis: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    return if (sameDay) "Today, $time"
    else SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis)) + ", $time"
}

@Composable
fun HistoryScreen(
    viewModel: CalculatorViewModel,
    settings: AppSettings,
    history: List<HistoryEntry>
) {
    val clipboard = LocalClipboardManager.current
    val scale = settings.fontSize.scale
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { viewModel.navigate(Screen.CALCULATOR) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                    modifier = Modifier.size(30.dp))
            }
            Text(
                "Calculation History",
                fontSize = (24 * scale).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (history.isNotEmpty()) {
                IconButton(onClick = { viewModel.onAcPressed() }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Clear history",
                        modifier = Modifier.size(28.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No calculations yet.\nEvery calculation you make will be saved here.",
                    textAlign = TextAlign.Center,
                    fontSize = (19 * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { viewModel.reopen(entry) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.expression, fontSize = (24 * scale).sp)
                                Text(
                                    "= ${entry.result}",
                                    color = CalcColors.EmeraldBright,
                                    fontSize = (32 * scale).sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    formatTimestamp(entry.timestampMillis),
                                    fontSize = (15 * scale).sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Text(
                                    "Tap to continue this calculation",
                                    fontSize = (13 * scale).sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                )
                            }
                            IconButton(onClick = {
                                clipboard.setText(
                                    AnnotatedString("${entry.expression} = ${entry.result}")
                                )
                                viewModel.showMessage("Copied")
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy",
                                    modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
            Text(
                "All calculations are saved",
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                textAlign = TextAlign.Center,
                fontSize = (15 * scale).sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun SettingsScreen(viewModel: CalculatorViewModel, settings: AppSettings) {
    val scale = settings.fontSize.scale
    var showTheme by remember { mutableStateOf(false) }
    var showFont by remember { mutableStateOf(false) }
    var showDecimals by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { viewModel.navigate(Screen.CALCULATOR) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                    modifier = Modifier.size(30.dp))
            }
            Text("Settings", fontSize = (26 * scale).sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))

        SettingsCard {
            SettingsRow("Theme", if (settings.theme == AppTheme.DARK) "Dark" else "Light", scale) {
                showTheme = true
            }
            HorizontalDivider()
            SettingsRow("Font Size", settings.fontSize.label, scale) { showFont = true }
        }
        Spacer(Modifier.height(14.dp))
        SettingsCard {
            SwitchRow("Button Sound", settings.buttonSound, scale) { viewModel.setButtonSound(it) }
            HorizontalDivider()
            SwitchRow("Vibration", settings.vibration, scale) { viewModel.setVibration(it) }
            HorizontalDivider()
            SettingsRow("Decimal Places", settings.decimalPlaces.toString(), scale) {
                showDecimals = true
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingsCard {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showAbout = true }
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Info, contentDescription = null)
                Spacer(Modifier.size(14.dp))
                Text("About App", fontSize = (20 * scale).sp, modifier = Modifier.weight(1f))
                Text("›", fontSize = (24 * scale).sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                        .background(CalcColors.Emerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text("Smart Calculator", fontSize = (22 * scale).sp, fontWeight = FontWeight.Bold)
                Text(
                    "Simple. Smart. Reliable.",
                    fontSize = (16 * scale).sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
    }

    if (showTheme) {
        ChoiceDialog(
            title = "Theme",
            options = listOf("Dark", "Light"),
            selected = if (settings.theme == AppTheme.DARK) "Dark" else "Light",
            onDismiss = { showTheme = false }
        ) { choice ->
            viewModel.setTheme(if (choice == "Dark") AppTheme.DARK else AppTheme.LIGHT)
            showTheme = false
        }
    }
    if (showFont) {
        ChoiceDialog(
            title = "Font Size",
            options = FontSizeOption.entries.map { it.label },
            selected = settings.fontSize.label,
            onDismiss = { showFont = false }
        ) { choice ->
            viewModel.setFontSize(FontSizeOption.entries.first { it.label == choice })
            showFont = false
        }
    }
    if (showDecimals) {
        ChoiceDialog(
            title = "Decimal Places",
            options = listOf("0", "2", "4", "6", "8"),
            selected = settings.decimalPlaces.toString(),
            onDismiss = { showDecimals = false }
        ) { choice ->
            viewModel.setDecimalPlaces(choice.toInt())
            showDecimals = false
        }
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("Smart Calculator") },
            text = {
                Text(
                    "Version 1.0\n\n" +
                        "A simple, reliable calculator. Every calculation is saved " +
                        "in History and stays there until you press AC and confirm " +
                        "clearing it.\n\nWorks fully offline. No ads, no account."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) { Column { content() } }
}

@Composable
private fun SettingsRow(label: String, value: String, scale: Float, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = (20 * scale).sp, modifier = Modifier.weight(1f))
        Text(
            value,
            fontSize = (19 * scale).sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )
        Spacer(Modifier.size(8.dp))
        Text("›", fontSize = (24 * scale).sp)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, scale: Float, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = (20 * scale).sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = CalcColors.Emerald, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<String>,
    selected: String,
    onDismiss: () -> Unit,
    onChoose: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onChoose(option) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onChoose(option) }
                        )
                        Spacer(Modifier.size(10.dp))
                        Text(option, fontSize = 20.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
