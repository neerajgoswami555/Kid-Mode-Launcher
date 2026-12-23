package com.soft.kidmodelauncher.data

import android.content.Context
import androidx.core.content.edit
import com.soft.kidmodelauncher.domain.HomeMode
import com.soft.kidmodelauncher.domain.PinAttempts

/** Everything the launcher must remember after a restart. Stays on the phone. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("kid_mode", Context.MODE_PRIVATE)

    var mode: HomeMode
        get() = if (prefs.getBoolean(KEY_KID_MODE, false)) HomeMode.KID else HomeMode.PARENT
        set(value) = prefs.edit { putBoolean(KEY_KID_MODE, value == HomeMode.KID) }

    var pinHash: String?
        get() = prefs.getString(KEY_PIN, null)
        set(value) = prefs.edit { putString(KEY_PIN, value) }

    var allowedPackages: Set<String>
        get() = prefs.getStringSet(KEY_ALLOWED, emptySet()).orEmpty().toSet()
        set(value) = prefs.edit { putStringSet(KEY_ALLOWED, value.toSet()) }

    var pinAttempts: PinAttempts
        get() = PinAttempts(prefs.getInt(KEY_FAILURES, 0), prefs.getLong(KEY_LOCKED_UNTIL, 0L))
        set(value) = prefs.edit {
            putInt(KEY_FAILURES, value.failures)
            putLong(KEY_LOCKED_UNTIL, value.lockedUntil)
        }

    private companion object {
        const val KEY_KID_MODE = "kid_mode_on"
        const val KEY_PIN = "pin_hash"
        const val KEY_ALLOWED = "allowed_packages"
        const val KEY_FAILURES = "pin_failures"
        const val KEY_LOCKED_UNTIL = "pin_locked_until"
    }
}
