package com.soft.kidmodelauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.provider.MediaStore
import android.provider.Settings
import android.provider.Telephony
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator

data class AppEntry(
    val component: ComponentName,
    val label: String,
    val icon: ImageBitmap
) {
    val packageName: String get() = component.packageName
    val key: String get() = component.flattenToShortString()
}

/** Lists and opens installed apps. Needs only the <queries> entry, not QUERY_ALL_PACKAGES. */
class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val user: UserHandle = Process.myUserHandle()
    private var callback: LauncherApps.Callback? = null

    /** Android Settings can turn this launcher off, so it can never be allowed in kid mode. */
    val blockedPackages: Set<String> = setOfNotNull(
        "com.android.settings",
        packageFor(Intent(Settings.ACTION_SETTINGS))
    )

    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val iconSize = (ICON_DP * context.resources.displayMetrics.density).toInt()
        val collator = Collator.getInstance()
        launcherApps.getActivityList(null, user)
            .filter { it.componentName.packageName != context.packageName }
            .map {
                AppEntry(
                    component = it.componentName,
                    label = it.label.toString(),
                    icon = it.getIcon(0).toBitmap(iconSize, iconSize).asImageBitmap()
                )
            }
            .sortedWith { a, b -> collator.compare(a.label, b.label) }
    }

    /** The phone's own dialler, messages, browser and camera apps, in that order. */
    suspend fun loadDockPackages(): List<String> = withContext(Dispatchers.IO) {
        listOfNotNull(
            packageFor(Intent(Intent.ACTION_DIAL)),
            Telephony.Sms.getDefaultSmsPackage(context),
            packageFor(Intent(Intent.ACTION_VIEW, "https://www.example.com".toUri())),
            packageFor(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        ).distinct()
    }

    private fun packageFor(intent: Intent): String? =
        intent.resolveActivity(context.packageManager)?.packageName

    /** Returns false if the app could not be opened, for example because it was just removed. */
    fun open(app: AppEntry): Boolean =
        runCatching { launcherApps.startMainActivity(app.component, user, null, null) }.isSuccess

    fun startWatching(onChange: () -> Unit) {
        val newCallback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) = onChange()
            override fun onPackageAdded(packageName: String, user: UserHandle) = onChange()
            override fun onPackageChanged(packageName: String, user: UserHandle) = onChange()
            override fun onPackagesAvailable(
                packageNames: Array<out String>, user: UserHandle, replacing: Boolean
            ) = onChange()
            override fun onPackagesUnavailable(
                packageNames: Array<out String>, user: UserHandle, replacing: Boolean
            ) = onChange()
        }
        callback = newCallback
        launcherApps.registerCallback(newCallback, Handler(Looper.getMainLooper()))
    }

    fun stopWatching() {
        callback?.let(launcherApps::unregisterCallback)
        callback = null
    }

    private companion object {
        const val ICON_DP = 72
    }
}
