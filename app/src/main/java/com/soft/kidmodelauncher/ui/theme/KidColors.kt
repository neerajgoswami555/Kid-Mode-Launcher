package com.soft.kidmodelauncher.ui.theme

import androidx.compose.ui.graphics.Color

val RocketIndigo = Color(0xFF4B3FD6)

/** Colours for the picture behind the kid home screen. */
data class KidScene(
    val skyTop: Color,
    val skyBottom: Color,
    val farHill: Color,
    val nearHill: Color,
    val text: Color
)

val KidDay = KidScene(
    skyTop = Color(0xFF8FD8F8),
    skyBottom = Color(0xFFE9F8FF),
    farHill = Color(0xFFB5E6A2),
    nearHill = Color(0xFF93D67F),
    text = Color(0xFF12314A)
)

val KidNight = KidScene(
    skyTop = Color(0xFF1B1650),
    skyBottom = Color(0xFF4B3FA8),
    farHill = Color(0xFF2C3E73),
    nearHill = Color(0xFF22315F),
    text = Color.White
)
