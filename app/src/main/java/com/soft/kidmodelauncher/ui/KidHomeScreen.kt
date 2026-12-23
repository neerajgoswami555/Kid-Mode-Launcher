package com.soft.kidmodelauncher.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.soft.kidmodelauncher.R
import com.soft.kidmodelauncher.data.AppEntry
import com.soft.kidmodelauncher.ui.theme.KidDay
import com.soft.kidmodelauncher.ui.theme.KidNight
import com.soft.kidmodelauncher.ui.theme.KidScene

@Composable
fun KidHomeScreen(
    now: Long,
    apps: List<AppEntry>,
    loading: Boolean,
    onOpenApp: (AppEntry) -> Unit,
    onParentClick: () -> Unit
) {
    val night = isNight(now)
    val scene = if (night) KidNight else KidDay

    Box(Modifier.fillMaxSize()) {
        KidBackground(scene, night)
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatClock(LocalContext.current, now),
                    color = scene.text,
                    style = MaterialTheme.typography.titleLarge
                )
                ParentButton(scene, onParentClick)
            }
            Text(
                greeting(now),
                Modifier.padding(top = 28.dp, bottom = 12.dp),
                color = scene.text,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            if (!loading && apps.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.kid_no_apps),
                        color = scene.text,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(100.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(apps, key = { it.key }) { app -> KidApp(app, scene) { onOpenApp(app) } }
                }
            }
        }
    }
}

@Composable
private fun greeting(now: Long): String = stringResource(
    when (hourOf(now)) {
        in 5..11 -> R.string.kid_morning
        in 12..16 -> R.string.kid_afternoon
        else -> R.string.kid_evening
    }
)

@Composable
private fun ParentButton(scene: KidScene, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = scene.text.copy(alpha = 0.12f),
        contentColor = scene.text
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_lock), contentDescription = null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.parent_button))
        }
    }
}

/** A white bubble with the app icon. It shrinks a little while pressed. */
@Composable
private fun KidApp(app: AppEntry, scene: KidScene, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "press")

    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
            Image(app.icon, contentDescription = null, Modifier.padding(18.dp).size(60.dp))
        }
        Text(
            app.label,
            Modifier.padding(top = 10.dp),
            color = scene.text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Sky, sun or moon, and two hills. Sizes follow the screen, so it also fits tablets. */
@Composable
private fun KidBackground(scene: KidScene, night: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(scene.skyTop, scene.skyBottom)))

        val lightCentre = Offset(w * 0.80f, h * 0.19f)
        val radius = 34.dp.toPx()
        if (night) {
            STARS.forEach { (x, y) ->
                drawCircle(Color.White.copy(alpha = 0.7f), 1.8.dp.toPx(), Offset(w * x, h * y))
            }
            drawCircle(Color(0xFFFFE9A8), radius, lightCentre)
            drawCircle(Color(0xFFF3D27A), radius * 0.2f, lightCentre + Offset(-radius * 0.3f, -radius * 0.2f))
            drawCircle(Color(0xFFF3D27A), radius * 0.13f, lightCentre + Offset(radius * 0.35f, radius * 0.3f))
        } else {
            drawCircle(Color(0x55FFE27A), radius * 1.5f, lightCentre)
            drawCircle(Color(0xFFFFD34D), radius, lightCentre)
        }

        drawOval(scene.farHill, Offset(-w * 0.35f, h * 0.82f), Size(w * 1.2f, h * 0.4f))
        drawOval(scene.nearHill, Offset(w * 0.2f, h * 0.87f), Size(w * 1.3f, h * 0.4f))
    }
}

private val STARS = listOf(
    0.08f to 0.10f, 0.30f to 0.07f, 0.52f to 0.12f, 0.92f to 0.09f, 0.62f to 0.23f,
    0.14f to 0.30f, 0.94f to 0.34f, 0.45f to 0.40f, 0.07f to 0.52f, 0.76f to 0.55f,
    0.34f to 0.64f, 0.90f to 0.70f
)
