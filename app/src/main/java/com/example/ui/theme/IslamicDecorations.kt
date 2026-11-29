package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws an Islamic 8-pointed Rub el Hizb star emblem with optional number inside.
 */
@Composable
fun IslamicStarBadge(
    text: String? = null,
    size: Dp = 40.dp,
    tint: Color = GoldPrimary,
    textColor: Color = tint,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.64f
            val left = (this.size.width - side) / 2f
            val top = (this.size.height - side) / 2f
            val stroke = Stroke(width = this.size.minDimension * 0.055f)

            drawRect(
                color = tint,
                topLeft = Offset(left, top),
                size = Size(side, side),
                style = stroke
            )
            rotate(degrees = 45f) {
                drawRect(
                    color = tint,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    style = stroke
                )
            }
        }
        if (text != null) {
            Text(
                text = text,
                color = textColor,
                fontSize = (size.value * 0.30f).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = CairoFontFamily,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Draws a luminous Islamic Crescent & Star motif.
 */
@Composable
fun CrescentAndStarsOrnament(
    modifier: Modifier = Modifier,
    color: Color = GoldBright
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.34f

        val outerPath = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
        }
        val innerR = r * 0.80f
        val offsetX = r * 0.38f
        val offsetY = -r * 0.14f
        val innerPath = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    cx + offsetX - innerR,
                    cy + offsetY - innerR,
                    cx + offsetX + innerR,
                    cy + offsetY + innerR
                )
            )
        }
        val crescent = Path.combine(
            androidx.compose.ui.graphics.PathOperation.Difference,
            outerPath,
            innerPath
        )
        drawPath(crescent, color = color)

        // Draw 5-pointed star next to crescent
        fun drawStar(starCx: Float, starCy: Float, starR: Float) {
            val starPath = Path()
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * PI / 5.0
                val rad = if (i % 2 == 0) starR else starR * 0.42f
                val x = starCx + (rad * cos(angle)).toFloat()
                val y = starCy + (rad * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(starPath, color = color)
        }
        drawStar(cx + r * 0.52f, cy - r * 0.25f, r * 0.24f)
        drawStar(cx - r * 1.15f, cy - r * 0.55f, r * 0.12f)
        drawStar(cx + r * 1.15f, cy + r * 0.45f, r * 0.11f)
    }
}

/**
 * Subtle repeating Islamic geometric diamond/octagram background pattern.
 */
@Composable
fun IslamicGeometricOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = GoldPrimary.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 72f
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val stroke = Stroke(width = 1.2f)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = c * step
                val cy = r * step
                val half = step * 0.34f
                drawRect(
                    color = lineColor,
                    topLeft = Offset(cx - half, cy - half),
                    size = Size(half * 2, half * 2),
                    style = stroke
                )
                rotate(45f, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(cx - half, cy - half),
                        size = Size(half * 2, half * 2),
                        style = stroke
                    )
                }
            }
        }
    }
}

/**
 * Ornamental Surah Header Banner modeled after classic Uthmani Mushafs.
 */
@Composable
fun SurahOrnamentalBanner(
    surahName: String,
    subtitle: String? = null,
    isNightMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isNightMode) MushafNightBorder else GoldPrimary
    val bgBrush = if (isNightMode) {
        Brush.horizontalGradient(listOf(EmeraldDark, ObsidianElevated, EmeraldDark))
    } else {
        Brush.horizontalGradient(listOf(GoldContainerLight, ParchmentCream, GoldContainerLight))
    }
    val textColor = if (isNightMode) GoldBright else EmeraldDark

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bgBrush, RoundedCornerShape(14.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IslamicStarBadge(size = 28.dp, tint = borderColor)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surahName,
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = 24.sp,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
            IslamicStarBadge(size = 28.dp, tint = borderColor)
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                color = textColor.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(top = 34.dp)
            )
        }
    }
}

@Composable
fun GoldenOrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = GoldPrimary.copy(alpha = 0.45f)
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
        IslamicStarBadge(
            size = 18.dp,
            tint = color,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
    }
}

/**
 * Delicate Islamic ornamental rosette frame around an Ayah number, modeled after the Madinah Mushaf.
 */
@Composable
fun AyahEndRosetteBadge(
    numberText: String,
    ringColor: Color = GoldPrimary,
    fillColor: Color = GoldContainerLight,
    textColor: Color = EmeraldDark,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = this.size.minDimension * 0.46f
            val innerR = this.size.minDimension * 0.34f

            drawCircle(
                color = fillColor,
                radius = outerR,
                center = Offset(cx, cy)
            )
            // Subtle 8-petal Islamic scalloped frame
            val petalPath = Path()
            val steps = 16
            for (i in 0 until steps) {
                val angle = i * (2.0 * PI / steps)
                val rad = if (i % 2 == 0) outerR else outerR * 0.84f
                val px = cx + (rad * cos(angle)).toFloat()
                val py = cy + (rad * sin(angle)).toFloat()
                if (i == 0) petalPath.moveTo(px, py) else petalPath.lineTo(px, py)
            }
            petalPath.close()
            drawPath(
                path = petalPath,
                color = ringColor,
                style = Stroke(width = (this.size.minDimension * 0.055f).coerceAtLeast(1.1f))
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.65f),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = 0.9f)
            )
        }
        Text(
            text = numberText,
            color = textColor,
            fontSize = (size.value * (if (numberText.length >= 3) 0.31f else 0.36f)).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = NaskhFontFamily,
            textAlign = TextAlign.Center
        )
    }
}

