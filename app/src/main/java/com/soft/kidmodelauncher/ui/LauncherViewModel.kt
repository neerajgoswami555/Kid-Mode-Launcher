package com.soft.kidmodelauncher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soft.kidmodelauncher.data.AppEntry
import com.soft.kidmodelauncher.data.AppRepository
import com.soft.kidmodelauncher.data.SettingsStore
import com.soft.kidmodelauncher.domain.HomeMode
import com.soft.kidmodelauncher.domain.PinAttempts
import com.soft.kidmodelauncher.domain.PinHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A screen shown on top of the current home screen. */
enum class Overlay { NONE, DRAWER, CREATE_PIN, EXIT_KID_MODE, CONFIRM_OLD_PIN, SETUP }

data class LauncherUiState(
    val mode: HomeMode,
    val hasPin: Boolean,
    val allowedPackages: Set<String>,
    val attempts: PinAttempts,
    val apps: List<AppEntry> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val blockedPackages: Set<String> = emptySet(),
    val loading: Boolean = true,
    val overlay: Overlay = Overlay.NONE,
    val checkingPin: Boolean = false
) {
    val kidApps: List<AppEntry> get() = apps.filter(::isAllowed)

    val dockApps: List<AppEntry>
        get() = dockPackages.mapNotNull { name -> apps.firstOrNull { it.packageName == name } }
            .ifEmpty { apps.take(4) }

    val selectableApps: List<AppEntry>
        get() = apps.filter { it.packageName !in blockedPackages }.distinctBy { it.packageName }

    fun isAllowed(app: AppEntry): Boolean =
        app.packageName in allowedPackages && app.packageName !in blockedPackages
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SettingsStore(application)
    private val repository = AppRepository(application)
    private var loadJob: Job? = null

    private val _state = MutableStateFlow(
        LauncherUiState(
            mode = store.mode,
            hasPin = store.pinHash != null,
            allowedPackages = store.allowedPackages,
            attempts = store.pinAttempts,
            blockedPackages = repository.blockedPackages
        )
    )
    val state: StateFlow<LauncherUiState> = _state.asStateFlow()

    init {
        reloadApps()
        repository.startWatching(::reloadApps)
    }

    override fun onCleared() = repository.stopWatching()

    private fun reloadApps() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val apps = repository.loadApps()
            val dock = repository.loadDockPackages()
            _state.update { it.copy(apps = apps, dockPackages = dock, loading = false) }
        }
    }

    /** Returns false if the app is not allowed or could not be opened. */
    fun openApp(app: AppEntry): Boolean {
        val current = _state.value
        if (current.mode == HomeMode.KID && !current.isAllowed(app)) return false
        return repository.open(app)
    }

    /** Called for the Home button, and for Back on an overlay. */
    fun closeOverlay() = show(Overlay.NONE)

    fun openDrawer() {
        if (_state.value.mode == HomeMode.PARENT) show(Overlay.DRAWER)
    }

    /** Turns kid mode on, or first asks for whatever is still missing. */
    fun enterKidMode() {
        val current = _state.value
        when {
            !current.hasPin -> show(Overlay.CREATE_PIN)
            current.allowedPackages.isEmpty() -> show(Overlay.SETUP)
            else -> setMode(HomeMode.KID)
        }
    }

    fun requestExitKidMode() = show(Overlay.EXIT_KID_MODE)

    fun openSetup() {
        val current = _state.value
        if (current.mode != HomeMode.PARENT) return
        show(if (current.hasPin) Overlay.SETUP else Overlay.CREATE_PIN)
    }

    fun requestPinChange() {
        if (_state.value.mode == HomeMode.PARENT) show(Overlay.CONFIRM_OLD_PIN)
    }

    fun setAllowed(app: AppEntry, allowed: Boolean) {
        val current = _state.value
        if (current.mode != HomeMode.PARENT || app.packageName in current.blockedPackages) return
        val updated =
            if (allowed) current.allowedPackages + app.packageName
            else current.allowedPackages - app.packageName
        store.allowedPackages = updated
        _state.update { it.copy(allowedPackages = updated) }
    }

    fun createPin(pin: String) {
        val current = _state.value
        if (current.overlay != Overlay.CREATE_PIN || current.checkingPin) return
        _state.update { it.copy(checkingPin = true) }
        viewModelScope.launch {
            store.pinHash = withContext(Dispatchers.Default) { PinHasher.hash(pin) }
            saveAttempts(PinAttempts())
            _state.update { it.copy(hasPin = true, checkingPin = false, overlay = Overlay.SETUP) }
        }
    }

    fun submitPin(pin: String) {
        val current = _state.value
        val stored = store.pinHash ?: return
        val asked = current.overlay
        if (asked != Overlay.EXIT_KID_MODE && asked != Overlay.CONFIRM_OLD_PIN) return
        if (current.checkingPin || current.attempts.remainingMillis(now()) > 0) return

        _state.update { it.copy(checkingPin = true) }
        viewModelScope.launch {
            val correct = withContext(Dispatchers.Default) { PinHasher.verify(pin, stored) }
            saveAttempts(if (correct) PinAttempts() else current.attempts.afterFailure(now()))
            _state.update { it.copy(checkingPin = false) }
            // Home may have been pressed while checking. Then the request is cancelled.
            if (!correct || _state.value.overlay != asked) return@launch
            if (asked == Overlay.EXIT_KID_MODE) setMode(HomeMode.PARENT) else show(Overlay.CREATE_PIN)
        }
    }

    private fun setMode(mode: HomeMode) {
        store.mode = mode
        _state.update { it.copy(mode = mode, overlay = Overlay.NONE) }
    }

    private fun saveAttempts(attempts: PinAttempts) {
        store.pinAttempts = attempts
        _state.update { it.copy(attempts = attempts) }
    }

    private fun show(overlay: Overlay) = _state.update { it.copy(overlay = overlay) }

    private fun now() = System.currentTimeMillis()
}
