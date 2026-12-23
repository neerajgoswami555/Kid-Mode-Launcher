package com.soft.kidmodelauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.soft.kidmodelauncher.R
import com.soft.kidmodelauncher.domain.PIN_LENGTH
import com.soft.kidmodelauncher.domain.PinAttempts
import kotlinx.coroutines.delay

/** Asks for a new PIN twice, and continues only when both entries match. */
@Composable
fun CreatePinScreen(busy: Boolean, onCreate: (String) -> Unit, onCancel: () -> Unit) {
    var first by remember { mutableStateOf<String?>(null) }
    var entered by remember { mutableStateOf("") }
    var mismatch by remember { mutableStateOf(false) }

    PinPad(
        title = stringResource(if (first == null) R.string.pin_create else R.string.pin_repeat),
        message = stringResource(if (mismatch) R.string.pin_mismatch else R.string.pin_create_hint),
        isError = mismatch,
        entered = entered,
        enabled = !busy,
        onEnteredChange = { value ->
            entered = value
            mismatch = false
            if (value.length == PIN_LENGTH) {
                val firstPin = first
                when {
                    firstPin == null -> first = value
                    firstPin == value -> onCreate(value)
                    else -> {
                        first = null
                        mismatch = true
                    }
                }
                entered = ""
            }
        },
        onCancel = onCancel
    )
}

@Composable
fun EnterPinScreen(
    title: String,
    attempts: PinAttempts,
    busy: Boolean,
    onSubmit: (String) -> Unit,
    onCancel: () -> Unit
) {
    var entered by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var remaining by remember(attempts) {
        mutableLongStateOf(attempts.remainingMillis(System.currentTimeMillis()))
    }
    LaunchedEffect(attempts) {
        while (remaining > 0) {
            delay(500)
            remaining = attempts.remainingMillis(System.currentTimeMillis())
        }
    }

    val locked = remaining > 0
    val wrong = submitted && !busy && attempts.failures > 0
    PinPad(
        title = title,
        message = when {
            locked -> stringResource(R.string.pin_locked, (remaining + 999) / 1000)
            wrong -> stringResource(R.string.pin_wrong)
            else -> ""
        },
        isError = locked || wrong,
        entered = entered,
        enabled = !busy && !locked,
        onEnteredChange = { value ->
            entered = value
            if (value.length == PIN_LENGTH) {
                submitted = true
                entered = ""
                onSubmit(value)
            }
        },
        onCancel = onCancel
    )
}

@Composable
private fun PinPad(
    title: String,
    message: String,
    isError: Boolean,
    entered: String,
    enabled: Boolean,
    onEnteredChange: (String) -> Unit,
    onCancel: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = if (isError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                minLines = 2
            )
            Spacer(Modifier.height(16.dp))
            PinDots(entered.length)
            Spacer(Modifier.height(32.dp))

            listOf("123", "456", "789").forEach { row ->
                Row {
                    row.forEach { digit ->
                        PinKey(digit.toString(), enabled) { onEnteredChange(entered + digit) }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(KEY_CELL), contentAlignment = Alignment.Center) {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                }
                PinKey("0", enabled) { onEnteredChange(entered + "0") }
                Box(Modifier.size(KEY_CELL), contentAlignment = Alignment.Center) {
                    TextButton(
                        onClick = { onEnteredChange(entered.dropLast(1)) },
                        enabled = enabled && entered.isNotEmpty()
                    ) { Text(stringResource(R.string.pin_delete)) }
                }
            }
        }
    }
}

@Composable
private fun PinDots(filled: Int) {
    val description = stringResource(R.string.pin_progress, filled, PIN_LENGTH)
    Row(
        modifier = Modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(PIN_LENGTH) { index ->
            val color = MaterialTheme.colorScheme.primary
            Box(
                Modifier
                    .size(16.dp)
                    .border(2.dp, color, CircleShape)
                    .then(if (index < filled) Modifier.background(color, CircleShape) else Modifier)
            )
        }
    }
}

@Composable
private fun PinKey(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(KEY_CELL), contentAlignment = Alignment.Center) {
        FilledTonalButton(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            modifier = Modifier.size(72.dp)
        ) { Text(label, style = MaterialTheme.typography.headlineSmall) }
    }
}

private val KEY_CELL = 88.dp
