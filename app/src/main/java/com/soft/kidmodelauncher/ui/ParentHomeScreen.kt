package com.soft.kidmodelauncher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soft.kidmodelauncher.R
import com.soft.kidmodelauncher.data.AppEntry
import com.soft.kidmodelauncher.ui.theme.RocketIndigo

/** Wallpaper, clock, kid mode card and dock. Swipe up, or tap search, for all apps. */
@Composable
fun ParentHomeScreen(
    now: Long,
    state: LauncherUiState,
    isDefaultHome: Boolean,
    onSetDefaultHome: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
    onEnterKidMode: () -> Unit,
    onOpenSetup: () -> Unit
) {
    var searchOnOpen by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .background(WallpaperShade)
                .pointerInput(Unit) {
                    var dragged = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragged = 0f },
                        onDragEnd = {
                            if (dragged < -SWIPE_DISTANCE.toPx()) {
                                searchOnOpen = false
                                onOpenDrawer()
                            }
                        }
                    ) { _, amount -> dragged += amount }
                }
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                formatClock(LocalContext.current, now),
                Modifier.padding(top = 40.dp),
                color = Color.White,
                fontSize = 84.sp,
                lineHeight = 90.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1
            )
            Text(
                formatDate(now),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.weight(1f))
            if (!isDefaultHome) DefaultHomeCard(onSetDefaultHome)
            KidModeCard(state.kidApps.size, onEnterKidMode, onOpenSetup)
            SearchPill {
                searchOnOpen = true
                onOpenDrawer()
            }
            Dock(state.dockApps, onOpenApp)
        }
        AnimatedVisibility(
            visible = state.overlay == Overlay.DRAWER,
            enter = slideInVertically { it / 3 } + fadeIn(),
            exit = slideOutVertically { it / 3 } + fadeOut()
        ) {
            AppDrawer(state.apps, state.loading, searchOnOpen, onOpenApp)
        }
    }
}

@Composable
private fun KidModeCard(appCount: Int, onStart: () -> Unit, onSetup: () -> Unit) {
    Surface(
        onClick = onSetup,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = RocketIndigo,
        contentColor = Color.White
    ) {
        Row(
            Modifier.padding(start = 20.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.kid_mode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (appCount == 0) stringResource(R.string.kid_mode_choose)
                    else pluralStringResource(R.plurals.kid_mode_apps, appCount, appCount),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = RocketIndigo
                )
            ) { Text(stringResource(R.string.start)) }
        }
    }
}

@Composable
private fun DefaultHomeCard(onSetDefaultHome: () -> Unit) {
    Surface(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(Modifier.padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 4.dp)) {
            Text(
                stringResource(R.string.default_home_message),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onSetDefaultHome, Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.default_home_button))
            }
        }
    }
}

@Composable
private fun SearchPill(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.22f),
        contentColor = Color.White
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null, Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.search_apps))
        }
    }
}

@Composable
private fun Dock(apps: List<AppEntry>, onOpenApp: (AppEntry) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        apps.forEach { app ->
            Image(
                app.icon,
                contentDescription = app.label,
                Modifier.clickable { onOpenApp(app) }.padding(6.dp).size(54.dp)
            )
        }
    }
}

@Composable
private fun AppDrawer(
    apps: List<AppEntry>,
    loading: Boolean,
    searchOnOpen: Boolean,
    onOpenApp: (AppEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val visibleApps = apps.filter { it.label.contains(query.trim(), ignoreCase = true) }

    LaunchedEffect(Unit) { if (searchOnOpen) focus.requestFocus() }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_apps)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).focusRequester(focus)
            )
            if (!loading && visibleApps.isEmpty()) {
                Text(stringResource(R.string.no_apps_found), Modifier.padding(24.dp))
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(80.dp),
                contentPadding = PaddingValues(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(visibleApps, key = { it.key }) { app ->
                    Column(
                        Modifier.clickable { onOpenApp(app) }.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(app.icon, contentDescription = null, Modifier.size(54.dp))
                        Text(
                            app.label,
                            Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private val SWIPE_DISTANCE = 60.dp

/** Darkens the top and bottom so white text stays readable on any wallpaper. */
private val WallpaperShade = Brush.verticalGradient(
    0f to Color.Black.copy(alpha = 0.45f),
    0.4f to Color.Black.copy(alpha = 0.10f),
    1f to Color.Black.copy(alpha = 0.55f)
)
