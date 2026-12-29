package com.barbar.app.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Reusable luxury Deep Navy + Warm Gold wave-patterned CTA button.
 */
@Composable
fun BarbarPatternButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .barberSkyPattern()
            .clickable(onClick = onClick)
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/**
 * Luxury Deep Navy gradient with subtle Warm Gold flowing hairstyle waves & barber scissor motif
 * for hero cards and primary buttons.
 */
fun Modifier.barberSkyPattern(): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF020617))
        )
    )
    val strokeColor = Color(0xFFF59E0B).copy(alpha = 0.075f)
    val stroke = Stroke(width = 1.2.dp.toPx())

    for (i in 0..3) {
        val yBase = size.height * (0.22f + i * 0.24f)
        val path = Path().apply {
            moveTo(-20f, yBase)
            cubicTo(
                size.width * 0.28f, yBase - 36f,
                size.width * 0.68f, yBase + 36f,
                size.width + 20f, yBase - 12f
            )
        }
        drawPath(path = path, color = strokeColor, style = stroke)
    }

    val cx = size.width - 34.dp.toPx()
    val cy = 30.dp.toPx()
    drawCircle(color = strokeColor, radius = 14.dp.toPx(), center = Offset(cx, cy), style = stroke)
    drawCircle(color = strokeColor, radius = 14.dp.toPx(), center = Offset(cx - 22.dp.toPx(), cy + 16.dp.toPx()), style = stroke)
}

/**
 * Soft Warm Ivory tint with delicate Warm Gold hair-wave arcs for secondary/info cards.
 */
fun Modifier.barberSoftPattern(): Modifier = this.drawBehind {
    drawRect(color = Color(0xFFFFFBEB))
    val strokeColor = Color(0xFFD97706).copy(alpha = 0.055f)
    val stroke = Stroke(width = 1.1.dp.toPx())
    for (i in 0..2) {
        val yBase = size.height * (0.25f + i * 0.3f)
        val path = Path().apply {
            moveTo(0f, yBase)
            cubicTo(
                size.width * 0.35f, yBase - 24f,
                size.width * 0.7f, yBase + 24f,
                size.width, yBase
            )
        }
        drawPath(path = path, color = strokeColor, style = stroke)
    }
}
