package com.soft.kidmodelauncher

import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.soft.kidmodelauncher.data.AppEntry
import com.soft.kidmodelauncher.domain.HomeMode
import com.soft.kidmodelauncher.ui.CreatePinScreen
import com.soft.kidmodelauncher.ui.EnterPinScreen
import com.soft.kidmodelauncher.ui.KidHomeScreen
import com.soft.kidmodelauncher.ui.LauncherViewModel
import com.soft.kidmodelauncher.ui.Overlay
import com.soft.kidmodelauncher.ui.ParentHomeScreen
import com.soft.kidmodelauncher.ui.SetupScreen
import com.soft.kidmodelauncher.ui.isNight
import com.soft.kidmodelauncher.ui.rememberNow
import com.soft.kidmodelauncher.ui.theme.KidModeLauncherTheme

private enum class BarIcons { AUTO, LIGHT, DARK }

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()
    private var isDefaultHome by mutableStateOf(true)

    // The result is ignored because onResume checks the role again.
    private val homeRoleRequest =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsState()
            val now = rememberNow()

            // Light icons on the wallpaper and night sky, dark icons on the day sky.
            val barIcons = when {
                state.overlay != Overlay.NONE -> BarIcons.AUTO
                state.mode == HomeMode.KID && !isNight(now) -> BarIcons.DARK
                else -> BarIcons.LIGHT
            }

            LaunchedEffect(barIcons) {
                val style = when (barIcons) {
                    BarIcons.AUTO -> SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
                    BarIcons.DARK -> SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    BarIcons.LIGHT -> SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            // A home screen has nothing behind it, so Back only ever closes an overlay.
            BackHandler { viewModel.closeOverlay() }

            KidModeLauncherTheme {
                when (state.overlay) {
                    Overlay.CREATE_PIN -> CreatePinScreen(
                        busy = state.checkingPin,
                        onCreate = viewModel::createPin,
                        onCancel = viewModel::closeOverlay
                    )
                    Overlay.EXIT_KID_MODE -> EnterPinScreen(
                        title = stringResource(R.string.pin_exit),
                        attempts = state.attempts,
                        busy = state.checkingPin,
                        onSubmit = viewModel::submitPin,
                        onCancel = viewModel::closeOverlay
                    )
                    Overlay.CONFIRM_OLD_PIN -> EnterPinScreen(
                        title = stringResource(R.string.pin_current),
                        attempts = state.attempts,
                        busy = state.checkingPin,
                        onSubmit = viewModel::submitPin,
                        onCancel = viewModel::closeOverlay
                    )
                    Overlay.SETUP -> SetupScreen(
                        state = state,
                        onSetAllowed = viewModel::setAllowed,
                        onChangePin = viewModel::requestPinChange,
                        onDone = viewModel::closeOverlay
                    )
                    Overlay.NONE, Overlay.DRAWER -> when (state.mode) {
                        HomeMode.PARENT -> ParentHomeScreen(
                            now = now,
                            state = state,
                            isDefaultHome = isDefaultHome,
                            onSetDefaultHome = ::requestHomeRole,
                            onOpenApp = ::openApp,
                            onOpenDrawer = viewModel::openDrawer,
                            onEnterKidMode = viewModel::enterKidMode,
                            onOpenSetup = viewModel::openSetup
                        )
                        HomeMode.KID -> KidHomeScreen(
                            now = now,
                            apps = state.kidApps,
                            loading = state.loading,
                            onOpenApp = ::openApp,
                            onParentClick = viewModel::requestExitKidMode
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isDefaultHome = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)
    }

    /** Pressing Home while the launcher is already open arrives here. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.closeOverlay()
    }

    private fun openApp(app: AppEntry) {
        if (viewModel.openApp(app)) {
            viewModel.closeOverlay()
        } else {
            Toast.makeText(this, R.string.app_open_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestHomeRole() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            homeRoleRequest.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
        }
    }
}
