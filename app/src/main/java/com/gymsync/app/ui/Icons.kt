package com.gymsync.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private fun icon(path: String, width: Float = 1.9f, filled: Boolean = false): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(path),
            fill = if (filled) SolidColor(Color.White) else null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()

object Icons {
    val home = icon("M4 11l8 -7 8 7v9h-5v-6H9v6H4z")
    val train = icon("M3 10v4M6 7v10M18 7v10M21 10v4M6 12h12")
    val food = icon("M7 3v7a3 3 0 0 0 6 0V3M10 13v8M10 3v7M18 21v-7c-2 0 -3 -2 -3 -5s1 -6 3 -6z")
    val person = icon("M12 12a4 4 0 1 0 0 -8a4 4 0 0 0 0 8zM4 21c1 -4 4 -6 8 -6s7 2 8 6")
    val check = icon("M5 13l4 4 10 -11", 3f)
    val play = icon("M8 5l11 7 -11 7z", filled = true)
    val back = icon("M15 5l-7 7 7 7")
    val next = icon("M9 5l7 7 -7 7")
    val more = icon("M5 12h.01M12 12h.01M19 12h.01", 3f)
    val plus = icon("M12 5v14M5 12h14", 2.4f)
    val minus = icon("M5 12h14", 2.4f)
    val close = icon("M6 6l12 12M18 6l-12 12")
    val search = icon("M11 18a7 7 0 1 0 0 -14a7 7 0 0 0 0 14zM16 16l4 4")
    val sun = icon("M12 8a4 4 0 1 0 0 8a4 4 0 0 0 0 -8zM12 2v2M12 20v2M2 12h2M20 12h2M5 5l1 1M18 18l1 1M19 5l-1 1M6 18l-1 1")
    val bowl = icon("M3 11h18a9 9 0 0 1 -18 0zM8 7c0 -2 2 -2 2 -4M13 7c0 -2 2 -2 2 -4")
    val moon = icon("M20 14a8 8 0 1 1 -10 -10a7 7 0 0 0 10 10z")
    val apple = icon("M12 8c-6 -4 -9 2 -7 7s5 7 7 5c2 2 5 0 7 -5s-1 -11 -7 -7zM12 8c0 -3 1 -4 3 -5")
}
