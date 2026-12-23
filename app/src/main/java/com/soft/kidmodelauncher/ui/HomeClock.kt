package com.soft.kidmodelauncher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import java.util.Locale

/** The current time, updated every minute and after the phone wakes up. */
@Composable
fun rememberNow(): Long {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                now = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter(Intent.ACTION_TIME_TICK).apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return now
}

fun hourOf(time: Long): Int =
    Calendar.getInstance().apply { timeInMillis = time }.get(Calendar.HOUR_OF_DAY)

fun isNight(time: Long): Boolean = hourOf(time).let { it >= 19 || it < 6 }

/** Time without AM or PM, following the phone's 12 or 24 hour setting. */
fun formatClock(context: Context, time: Long): String =
    DateFormat.format(if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm", time).toString()

fun formatDate(time: Long): String =
    DateFormat.format(DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEdMMMM"), time)
        .toString()
