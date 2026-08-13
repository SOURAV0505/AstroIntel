package com.astrointel.jyotish.ui.components

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.domain.ganita.AstroMath
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.model.PlanetPosition
import com.astrointel.jyotish.domain.model.Rashi
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun ClassicalChartView(
    style: ChartStyle,
    lagnaLon: Double,
    planets: List<PlanetPosition>,
    modifier: Modifier = Modifier
) {
    val byHouse = planets.groupBy { it.house }
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(4.dp)
    ) {
        when (style) {
            ChartStyle.NORTH -> drawNorthIndian(lagnaLon, byHouse)
            ChartStyle.SOUTH -> drawSouthIndian(lagnaLon, byHouse)
            ChartStyle.EAST -> drawEastIndian(lagnaLon, byHouse)
        }
    }
}

private fun DrawScope.drawNorthIndian(
    lagnaLon: Double,
    byHouse: Map<Int, List<PlanetPosition>>
) {
    val edge = RadioCyan.copy(alpha = 0.85f)
    val w = size.width
    val h = size.height
    val pad = w * 0.04f
    val left = pad
    val top = pad
    val right = w - pad
    val bottom = h - pad
    val cx = (left + right) / 2
    val cy = (top + bottom) / 2

    drawRect(color = edge, topLeft = Offset(left, top), size = Size(right - left, bottom - top), style = Stroke(2.5f))
    drawLine(edge, Offset(left, top), Offset(right, bottom), strokeWidth = 2.5f)
    drawLine(edge, Offset(right, top), Offset(left, bottom), strokeWidth = 2.5f)
    drawLine(edge, Offset(cx, top), Offset(cx, bottom), strokeWidth = 1.8f)
    drawLine(edge, Offset(left, cy), Offset(right, cy), strokeWidth = 1.8f)
    drawLine(LiquidGold.copy(alpha = 0.5f), Offset(cx, top), Offset(right, cy), strokeWidth = 1.2f)
    drawLine(LiquidGold.copy(alpha = 0.5f), Offset(right, cy), Offset(cx, bottom), strokeWidth = 1.2f)
    drawLine(LiquidGold.copy(alpha = 0.5f), Offset(cx, bottom), Offset(left, cy), strokeWidth = 1.2f)
    drawLine(LiquidGold.copy(alpha = 0.5f), Offset(left, cy), Offset(cx, top), strokeWidth = 1.2f)

    val centers = northHouseCenters(left, top, right, bottom, cx, cy)
    val lagnaSign = AstroMath.signIndex(lagnaLon)

    for (house in 1..12) {
        val center = centers[house - 1]
        val signIdx = Math.floorMod(lagnaSign + house - 1, 12)
        val signNum = signIdx + 1
        drawTextNative(signNum.toString(), center.x, center.y - 18f, LiquidGold, 28f, true)
        val labels = byHouse[house].orEmpty().joinToString(" ") { it.planet.shortName }
        if (labels.isNotEmpty()) {
            drawTextNative(labels, center.x, center.y + 10f, TextPrimary, 26f, false)
        }
        if (house == 1) {
            drawTextNative("Asc", center.x, center.y + 32f, PhosphorLime, 22f, true)
        }
    }
}

private fun northHouseCenters(
    left: Float, top: Float, right: Float, bottom: Float, cx: Float, cy: Float
): List<Offset> {
    val mx = (left + cx) / 2
    val my = (top + cy) / 2
    val px = (right + cx) / 2
    val py = (bottom + cy) / 2
    return listOf(
        Offset(cx, top + (cy - top) * 0.28f),
        Offset(px + (right - px) * 0.15f, my),
        Offset(right - (right - cx) * 0.22f, cy),
        Offset(px + (right - px) * 0.15f, py),
        Offset(cx, bottom - (bottom - cy) * 0.28f),
        Offset(mx - (mx - left) * 0.1f, py),
        Offset(left + (cx - left) * 0.22f, cy),
        Offset(mx - (mx - left) * 0.1f, my),
        Offset(cx + (right - left) * 0.18f, top + (cy - top) * 0.55f),
        Offset(cx, cy),
        Offset(cx - (right - left) * 0.18f, top + (cy - top) * 0.55f),
        Offset(cx + (right - left) * 0.12f, cy - (cy - top) * 0.05f)
    )
}

private fun DrawScope.drawSouthIndian(
    lagnaLon: Double,
    byHouse: Map<Int, List<PlanetPosition>>
) {
    val edge = RadioCyan.copy(alpha = 0.9f)
    val w = size.width
    val h = size.height
    val pad = w * 0.05f
    val cellW = (w - 2 * pad) / 4f
    val cellH = (h - 2 * pad) / 4f

    for (r in 0..3) {
        for (c in 0..3) {
            if (r in 1..2 && c in 1..2) continue
            val x = pad + c * cellW
            val y = pad + r * cellH
            drawRect(edge, Offset(x, y), Size(cellW, cellH), style = Stroke(2f))
        }
    }
    drawRect(
        LiquidGold.copy(alpha = 0.6f),
        Offset(pad + cellW, pad + cellH),
        Size(cellW * 2, cellH * 2),
        style = Stroke(2f)
    )
    drawTextNative("RASI", pad + cellW * 2, pad + cellH * 2, LiquidGold, 32f, true)

    val signCells = mapOf(
        0 to Offset(pad + cellW * 1.5f, pad + cellH * 0.5f),
        1 to Offset(pad + cellW * 2.5f, pad + cellH * 0.5f),
        2 to Offset(pad + cellW * 3.5f, pad + cellH * 0.5f),
        3 to Offset(pad + cellW * 3.5f, pad + cellH * 1.5f),
        4 to Offset(pad + cellW * 3.5f, pad + cellH * 2.5f),
        5 to Offset(pad + cellW * 3.5f, pad + cellH * 3.5f),
        6 to Offset(pad + cellW * 2.5f, pad + cellH * 3.5f),
        7 to Offset(pad + cellW * 1.5f, pad + cellH * 3.5f),
        8 to Offset(pad + cellW * 0.5f, pad + cellH * 3.5f),
        9 to Offset(pad + cellW * 0.5f, pad + cellH * 2.5f),
        10 to Offset(pad + cellW * 0.5f, pad + cellH * 1.5f),
        11 to Offset(pad + cellW * 0.5f, pad + cellH * 0.5f)
    )

    val lagnaSign = AstroMath.signIndex(lagnaLon)
    for (sign in 0..11) {
        val center = signCells.getValue(sign)
        val house = Math.floorMod(sign - lagnaSign, 12) + 1
        val rashi = Rashi.fromIndex(sign)
        drawTextNative(rashi.displayName.take(3), center.x, center.y - 16f, LiquidGold, 22f, true)
        if (house == 1) {
            drawTextNative("Asc", center.x, center.y + 28f, PhosphorLime, 20f, true)
        }
        val labels = byHouse[house].orEmpty().joinToString(" ") { it.planet.shortName }
        if (labels.isNotEmpty()) {
            drawTextNative(labels, center.x, center.y + 6f, TextPrimary, 24f, false)
        }
    }
}

private fun DrawScope.drawEastIndian(
    lagnaLon: Double,
    byHouse: Map<Int, List<PlanetPosition>>
) {
    val edge = ElectricMagenta.copy(alpha = 0.85f)
    val w = size.width
    val h = size.height
    val pad = w * 0.05f
    val left = pad
    val top = pad
    val right = w - pad
    val bottom = h - pad
    val cx = (left + right) / 2
    val cy = (top + bottom) / 2

    drawRect(edge, Offset(left, top), Size(right - left, bottom - top), style = Stroke(2.5f))
    drawLine(edge, Offset(left, top), Offset(right, bottom), strokeWidth = 2f)
    drawLine(edge, Offset(right, top), Offset(left, bottom), strokeWidth = 2f)
    drawLine(RadioCyan, Offset(left, cy), Offset(right, cy), strokeWidth = 2f)
    drawLine(RadioCyan, Offset(cx, top), Offset(cx, bottom), strokeWidth = 1.5f)

    val centers = listOf(
        Offset(cx, top + (cy - top) * 0.35f),
        Offset((cx + right) / 2, top + (cy - top) * 0.35f),
        Offset(right - (right - cx) * 0.28f, cy),
        Offset((cx + right) / 2, bottom - (bottom - cy) * 0.35f),
        Offset(cx, bottom - (bottom - cy) * 0.35f),
        Offset((left + cx) / 2, bottom - (bottom - cy) * 0.35f),
        Offset(left + (cx - left) * 0.28f, cy),
        Offset((left + cx) / 2, top + (cy - top) * 0.35f),
        Offset((cx + right) / 2 + 10f, cy - 20f),
        Offset(cx + 20f, cy + 10f),
        Offset((left + cx) / 2 - 10f, cy - 20f),
        Offset(cx - 20f, cy + 10f)
    )
    val lagnaSign = AstroMath.signIndex(lagnaLon)
    for (house in 1..12) {
        val center = centers[house - 1]
        val signIdx = Math.floorMod(lagnaSign + house - 1, 12)
        drawTextNative("${signIdx + 1}", center.x, center.y - 14f, LiquidGold, 26f, true)
        val labels = byHouse[house].orEmpty().joinToString(" ") { it.planet.shortName }
        if (labels.isNotEmpty()) {
            drawTextNative(labels, center.x, center.y + 10f, TextPrimary, 24f, false)
        }
        if (house == 1) drawTextNative("L", center.x, center.y + 28f, PhosphorLime, 22f, true)
    }
}

private fun DrawScope.drawTextNative(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    textSize: Float,
    bold: Boolean
) {
    val paint = AndroidPaint().apply {
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        this.textSize = textSize
        this.textAlign = AndroidPaint.Align.CENTER
        this.isAntiAlias = true
        this.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}
