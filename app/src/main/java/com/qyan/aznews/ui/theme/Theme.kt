package com.qyan.aznews.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Red = Color(0xFFE2231A)
val RedDeep = Color(0xFFC41612)
val Paper = Color(0xFFF6F1EA)
val Ink = Color(0xFF1D1B19)
val Mute = Color(0xFF8D8680)
val Card = Color(0xFFFFFCF8)
val Line = Color(0xFFE8DFD6)
val ChipOn = Color(0xFFFFE8E4)

private val colors = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    secondary = RedDeep,
    background = Paper,
    surface = Card,
    onSurface = Ink,
)

@Composable
fun AzNewsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
