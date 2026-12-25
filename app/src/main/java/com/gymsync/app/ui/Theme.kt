package com.gymsync.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.gymsync.app.R

/** Everything sits on an 8 dp grid, with 4 dp as the half step for small parts. */
object Space {
    val half = 4.dp
    val one = 8.dp
    val two = 16.dp
    val three = 24.dp
    val four = 32.dp
    /** The smallest a button can be. */
    val touch = 48.dp
}

object Tone {
    val background = Color(0xFF0A0E0C)
    val card = Color(0xFF141A17)
    val raised = Color(0xFF1F2823)
    val line = Color(0xFF3B4A43)
    val ink = Color(0xFFF3F8F5)
    val quiet = Color(0xFF9AAAA1)
    val green = Color(0xFF2BE08F)
    val greenSoft = Color(0xFF1B7A50)
    val greenDeep = Color(0xFF0F3D29)
    val onGreen = Color(0xFF04170E)
    val onGreenQuiet = Color(0xFF0B4A2F)
    val blue = Color(0xFF7CC4FF)
    val amber = Color(0xFFFFC46B)
    val red = Color(0xFFFF8A80)
}

object Corner {
    val small = RoundedCornerShape(16.dp)
    val medium = RoundedCornerShape(24.dp)
    val large = RoundedCornerShape(32.dp)
    val pill = RoundedCornerShape(50)
}

private val Body = FontFamily(
    Font(R.font.inter_500, FontWeight(500)),
    Font(R.font.inter_600, FontWeight(600)),
    Font(R.font.inter_700, FontWeight(700)),
)
private val Heading = FontFamily(
    Font(R.font.manrope_700, FontWeight(700)),
    Font(R.font.manrope_800, FontWeight(800)),
)

private fun heading(size: Int, line: Int, weight: Int = 800) =
    TextStyle(fontFamily = Heading, fontWeight = FontWeight(weight), fontSize = size.sp, lineHeight = line.sp, letterSpacing = (-0.03).em)

private fun body(size: Int, line: Int, weight: Int = 500) =
    TextStyle(fontFamily = Body, fontWeight = FontWeight(weight), fontSize = size.sp, lineHeight = line.sp, letterSpacing = 0.sp)

private val type = Typography(
    // Digits of equal width, so the countdown doesn't wobble.
    displayMedium = heading(48, 56).copy(fontFeatureSettings = "tnum"),
    headlineLarge = heading(32, 40),
    headlineMedium = heading(28, 32),
    titleLarge = heading(18, 24, 700),
    titleMedium = body(16, 24, 600),
    titleSmall = body(14, 20, 600),
    bodyLarge = body(16, 24),
    bodyMedium = body(14, 20),
    bodySmall = body(13, 16),
    labelLarge = body(16, 24, 700),
    labelMedium = body(12, 16, 600),
    labelSmall = body(12, 16),
)

private val colors = darkColorScheme(
    primary = Tone.green, onPrimary = Tone.onGreen,
    primaryContainer = Tone.greenDeep, onPrimaryContainer = Tone.green,
    secondaryContainer = Tone.greenDeep, onSecondaryContainer = Tone.green,
    background = Tone.background, onBackground = Tone.ink,
    surface = Tone.background, onSurface = Tone.ink, onSurfaceVariant = Tone.quiet,
    surfaceContainerLow = Tone.card, surfaceContainer = Tone.card, surfaceContainerHigh = Tone.card, surfaceContainerHighest = Tone.raised,
    outline = Tone.line, outlineVariant = Tone.raised, error = Tone.red,
)

@Composable
fun GymSyncTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = colors, typography = type, content = content)
