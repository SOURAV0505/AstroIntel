package com.astrointel.jyotish.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.ui.theme.Amethyst
import com.astrointel.jyotish.ui.theme.CalmBg
import com.astrointel.jyotish.ui.theme.CalmCard
import com.astrointel.jyotish.ui.theme.CalmEdgeBrush
import com.astrointel.jyotish.ui.theme.CalmGold
import com.astrointel.jyotish.ui.theme.CalmGradient
import com.astrointel.jyotish.ui.theme.CardGlass
import com.astrointel.jyotish.ui.theme.CardGlassDeep
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.HotPink
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.LocalAppUiMode
import com.astrointel.jyotish.ui.theme.NebulaBlue
import com.astrointel.jyotish.ui.theme.NeonEdgeBrush
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.PrismBrush
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarFlare
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.Starburst
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary
import com.astrointel.jyotish.ui.theme.UltraViolet
import com.astrointel.jyotish.ui.theme.VoidBlack
import com.astrointel.jyotish.ui.theme.VoidGradient
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/* ═══════════════════════════════════════════════════════════
   COSMIC (maximalist) + CALM (quiet luxury) surfaces
   ═══════════════════════════════════════════════════════════ */

@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val uiMode = LocalAppUiMode.current
    if (uiMode == AppUiMode.CALM) {
        Box(modifier = modifier.fillMaxSize().background(CalmBg)) {
            Canvas(Modifier.fillMaxSize()) { drawRect(brush = CalmGradient) }
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                content = content
            )
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "cosmos")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(90000, easing = LinearEasing)),
        label = "spin"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200), RepeatMode.Reverse),
        label = "pulse"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val stars = remember {
        List(140) {
            StarSpec(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                r = Random.nextFloat() * 2.4f + 0.4f,
                a = Random.nextFloat() * 0.7f + 0.3f,
                twinkle = Random.nextFloat()
            )
        }
    }

    Box(modifier = modifier.fillMaxSize().background(VoidBlack)) {
        // Layered nebula void
        Canvas(Modifier.fillMaxSize()) {
            drawRect(brush = VoidGradient)

            // Nebula blobs
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(ElectricMagenta.copy(alpha = 0.35f * pulse), Color.Transparent),
                    center = Offset(w * (0.2f + drift * 0.08f), h * 0.18f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * (0.2f + drift * 0.08f), h * 0.18f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(RadioCyan.copy(alpha = 0.28f * pulse), NebulaBlue.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(w * (0.82f - drift * 0.06f), h * 0.32f),
                    radius = w * 0.5f
                ),
                radius = w * 0.5f,
                center = Offset(w * (0.82f - drift * 0.06f), h * 0.32f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(SolarOrange.copy(alpha = 0.18f), Amethyst.copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(w * 0.5f, h * (0.72f + drift * 0.04f)),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.5f, h * (0.72f + drift * 0.04f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(PhosphorLime.copy(alpha = 0.08f * pulse), Color.Transparent),
                    center = Offset(w * 0.15f, h * 0.85f),
                    radius = w * 0.4f
                ),
                radius = w * 0.4f,
                center = Offset(w * 0.15f, h * 0.85f)
            )

            // Rotating sacred geometry ring (far field)
            rotate(spin * 0.35f, pivot = Offset(w * 0.5f, h * 0.42f)) {
                val cx = w * 0.5f
                val cy = h * 0.42f
                val rr = minOf(w, h) * 0.42f
                for (i in 0 until 12) {
                    val a1 = i * 30f * (PI.toFloat() / 180f)
                    val a2 = (i + 4) * 30f * (PI.toFloat() / 180f)
                    drawLine(
                        color = LiquidGold.copy(alpha = 0.12f),
                        start = Offset(cx + rr * cos(a1), cy + rr * sin(a1)),
                        end = Offset(cx + rr * cos(a2), cy + rr * sin(a2)),
                        strokeWidth = 1.2f
                    )
                }
                drawCircle(
                    color = ElectricMagenta.copy(alpha = 0.15f),
                    radius = rr,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = RadioCyan.copy(alpha = 0.12f),
                    radius = rr * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1f)
                )
            }

            // Starfield + twinkle
            stars.forEach { s ->
                val tw = 0.4f + 0.6f * ((sin((spin / 40f + s.twinkle * 6.28f).toDouble()).toFloat() + 1f) / 2f)
                drawCircle(
                    color = Starburst.copy(alpha = s.a * tw * pulse.coerceAtMost(1f)),
                    radius = s.r,
                    center = Offset(s.x * w, s.y * h)
                )
                if (s.r > 1.8f) {
                    // cross sparkle
                    val p = Offset(s.x * w, s.y * h)
                    val arm = s.r * 2.2f
                    drawLine(Starburst.copy(alpha = 0.25f * tw), p.copy(x = p.x - arm), p.copy(x = p.x + arm), 1f)
                    drawLine(Starburst.copy(alpha = 0.25f * tw), p.copy(y = p.y - arm), p.copy(y = p.y + arm), 1f)
                }
            }

            // Orbiting micro particles
            val ox = w * 0.5f
            val oy = h * 0.4f
            for (i in 0 until 18) {
                val ang = Math.toRadians((spin + i * 20.0))
                val rad = minOf(w, h) * (0.22f + (i % 5) * 0.04f)
                val col = when (i % 4) {
                    0 -> RadioCyan
                    1 -> ElectricMagenta
                    2 -> LiquidGold
                    else -> PhosphorLime
                }
                drawCircle(
                    color = col.copy(alpha = 0.55f),
                    radius = 2.5f + (i % 3),
                    center = Offset(ox + rad * cos(ang).toFloat(), oy + rad * sin(ang).toFloat())
                )
            }
        }

        // Soft light-leak overlays
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(HotPink.copy(alpha = 0.08f * pulse), Color.Transparent),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            content = content
        )
    }
}

private data class StarSpec(
    val x: Float,
    val y: Float,
    val r: Float,
    val a: Float,
    val twinkle: Float
)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    dense: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val calm = LocalAppUiMode.current == AppUiMode.CALM
    if (calm) {
        val shape = RoundedCornerShape(16.dp)
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(CalmCard)
                .border(1.dp, CalmGold.copy(alpha = 0.28f), shape)
                .padding(if (dense) 14.dp else 18.dp),
            content = content
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "cardglow")
    val glow by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800), RepeatMode.Reverse),
        label = "g"
    )
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = ElectricMagenta.copy(alpha = 0.45f * glow), spotColor = RadioCyan.copy(alpha = 0.5f * glow))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xEE2A0A4A),
                        CardGlass,
                        CardGlassDeep,
                        Color(0xF00A1830)
                    )
                )
            )
            .border(1.5.dp, NeonEdgeBrush, shape)
            .drawBehind {
                // inner prism rim
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(
                            RadioCyan.copy(alpha = 0.25f * glow),
                            Color.Transparent,
                            ElectricMagenta.copy(alpha = 0.3f * glow),
                            LiquidGold.copy(alpha = 0.15f)
                        )
                    ),
                    style = Stroke(width = 3f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(22.dp.toPx())
                )
                // corner starbursts
                val m = 14.dp.toPx()
                listOf(
                    Offset(m, m),
                    Offset(size.width - m, m),
                    Offset(m, size.height - m),
                    Offset(size.width - m, size.height - m)
                ).forEach { o ->
                    drawCircle(LiquidGold.copy(alpha = 0.55f * glow), 3f, o)
                    drawCircle(Starburst.copy(alpha = 0.35f * glow), 1.5f, o)
                }
            }
            .padding(if (dense) 14.dp else 18.dp),
        content = content
    )
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val calm = LocalAppUiMode.current == AppUiMode.CALM
    if (calm) {
        val shape = RoundedCornerShape(14.dp)
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.fillMaxWidth().height(52.dp).border(1.dp, CalmEdgeBrush, shape),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = CalmGold.copy(alpha = 0.18f),
                contentColor = CalmGold,
                disabledContainerColor = CalmCard
            )
        ) {
            Text(text, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "btn")
    val pulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "bp"
    )
    val shape = RoundedCornerShape(18.dp)

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = (14 * pulse).dp,
                shape = shape,
                ambientColor = ElectricMagenta.copy(alpha = 0.7f),
                spotColor = RadioCyan.copy(alpha = 0.8f)
            )
            .border(1.5.dp, PrismBrush, shape),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextPrimary,
            disabledContainerColor = ElectricMagenta.copy(alpha = 0.2f)
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            ElectricMagenta.copy(alpha = 0.95f),
                            HotPink.copy(alpha = 0.9f),
                            UltraViolet.copy(alpha = 0.95f),
                            ElectricMagenta.copy(alpha = 0.95f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // sheen
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Starburst.copy(alpha = 0.18f * pulse),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f)
                            )
                        )
                    )
            )
            Text(
                text = "✦  $text  ✦",
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                style = TextStyle(
                    shadow = Shadow(RadioCyan, Offset(0f, 0f), 18f * pulse)
                )
            )
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .border(1.5.dp, Brush.linearGradient(listOf(RadioCyan, PhosphorLime, RadioCyan)), shape),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0x6610A0B0),
            contentColor = RadioCyan
        )
    ) {
        Text(
            "◇  $text  ◇",
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            style = TextStyle(shadow = Shadow(RadioCyan, blurRadius = 12f))
        )
    }
}

@Composable
fun OrnateTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 40
) {
    val transition = rememberInfiniteTransition(label = "title")
    val glow by transition.animateFloat(
        initialValue = 14f,
        targetValue = 32f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "tg"
    )
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(18.dp)) {
            val mid = size.width / 2
            drawLine(
                brush = PrismBrush,
                start = Offset(20f, size.height / 2),
                end = Offset(size.width - 20f, size.height / 2),
                strokeWidth = 2f
            )
            drawCircle(LiquidGold, 5f, Offset(mid, size.height / 2))
            drawCircle(Starburst, 2f, Offset(mid, size.height / 2))
            for (i in 1..4) {
                drawCircle(RadioCyan.copy(alpha = 0.6f), 2f, Offset(mid - i * 28f, size.height / 2))
                drawCircle(ElectricMagenta.copy(alpha = 0.6f), 2f, Offset(mid + i * 28f, size.height / 2))
            }
        }
        // layered glow stack
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = ElectricMagenta.copy(alpha = 0.45f),
                    fontSize = (fontSize + 2).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    shadow = Shadow(ElectricMagenta, Offset(0f, 0f), glow * 1.4f)
                )
            )
            Text(
                text = text,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    brush = PrismBrush,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    shadow = Shadow(RadioCyan, Offset(0f, 0f), glow)
                )
            )
        }
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val mid = size.width / 2
            drawLine(LiquidGold.copy(alpha = 0.7f), Offset(mid - 70f, 4f), Offset(mid + 70f, 4f), 1.5f)
            drawCircle(PhosphorLime, 3.5f, Offset(mid, 4f))
            drawCircle(HotPink.copy(alpha = 0.7f), 2.5f, Offset(mid - 48f, 4f))
            drawCircle(RadioCyan.copy(alpha = 0.7f), 2.5f, Offset(mid + 48f, 4f))
        }
    }
}

@Composable
fun GlowText(
    text: String,
    color: Color = RadioCyan,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            color = color,
            shadow = Shadow(color, Offset(0f, 0f), 16f)
        ),
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SectionTitle(text: String, accent: Color = LiquidGold) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Canvas(Modifier.size(18.dp)) {
            drawCircle(accent, 4f, center)
            drawCircle(accent.copy(alpha = 0.3f), 8f, center, style = Stroke(1.5f))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 6.dp)
        )
        Spacer(Modifier.weight(1f))
        Canvas(Modifier.height(2.dp).weight(0.8f)) {
            drawLine(
                brush = Brush.horizontalGradient(listOf(accent, Color.Transparent)),
                start = Offset(0f, size.height / 2),
                end = Offset(size.width, size.height / 2),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
fun BulletList(items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { line ->
            Row {
                Text("◈ ", color = RadioCyan, fontWeight = FontWeight.Bold)
                Text(line, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            }
        }
    }
}

@Composable
fun SystemsBanner() {
    val transition = rememberInfiniteTransition(label = "banner")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "sh"
    )
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xCC2A0060),
                        Color(0xCC004060),
                        Color(0xCC3A0068),
                        Color(0xCC002848)
                    )
                )
            )
            .border(1.dp, PrismBrush, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.systems_banner_title),
                color = LiquidGold,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp,
                fontSize = 13.sp,
                style = TextStyle(shadow = Shadow(LiquidGold, blurRadius = 10f * (0.5f + shimmer * 0.5f)))
            )
            Spacer(Modifier.height(4.dp))
            Text(
                androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.systems_banner),
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Maps internal status codes to honest, non-doom labels.
 * "strong" is multi-system agreement — not a life-event probability.
 */
fun readingStatusLabel(status: String): String = when (status.lowercase()) {
    "strong" -> "Indicated"
    "conditional" -> "Mixed"
    else -> "Unclear"
}

@Composable
fun StatusChip(status: String) {
    val color = when (status.lowercase()) {
        "strong" -> PhosphorLime
        "conditional" -> SolarFlare
        else -> TextMuted
    }
    val label = androidx.compose.ui.res.stringResource(
        when (status.lowercase()) {
            "strong" -> com.astrointel.jyotish.R.string.status_indicated
            "conditional" -> com.astrointel.jyotish.R.string.status_mixed
            else -> com.astrointel.jyotish.R.string.status_unclear
        }
    )
    Text(
        text = "◆ $label ◆",
        color = color,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.sp,
        fontSize = 11.sp,
        style = TextStyle(shadow = Shadow(color, blurRadius = 12f)),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(color.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.4f), color.copy(alpha = 0.2f))
                )
            )
            .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
fun DharmaFooter(note: String) {
    Spacer(Modifier.height(12.dp))
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ॐ", color = LiquidGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(8.dp))
            Text("DHARMA NOTE", color = LiquidGold, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(note, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
    }
}

/**
 * Hero maximalist zodiac mandala for Home + Chart.
 */
@Composable
fun MaximalistZodiacMandala(
    modifier: Modifier = Modifier,
    lagna: Double? = null,
    planets: Map<String, Double> = emptyMap(),
    size: Dp = 320.dp
) {
    val transition = rememberInfiniteTransition(label = "mandala")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(48000, easing = LinearEasing)),
        label = "ms"
    )
    val counterSpin by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(36000, easing = LinearEasing)),
        label = "mcs"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "mp"
    )

    val signs = listOf("♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓")

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2, this.size.height / 2)
            val r = this.size.minDimension / 2 * 0.92f

            // outer glow discs
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(ElectricMagenta.copy(alpha = 0.35f * pulse), Color.Transparent),
                    center = c,
                    radius = r * 1.15f
                ),
                radius = r * 1.15f,
                center = c
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(RadioCyan.copy(alpha = 0.25f), Color.Transparent),
                    center = c,
                    radius = r * 1.05f
                ),
                radius = r * 1.05f,
                center = c
            )

            // liquid chrome rings
            for (i in 0..5) {
                val rr = r * (0.35f + i * 0.12f)
                val col = when (i % 3) {
                    0 -> LiquidGold.copy(alpha = 0.55f)
                    1 -> RadioCyan.copy(alpha = 0.5f)
                    else -> ElectricMagenta.copy(alpha = 0.45f)
                }
                drawCircle(col, rr, c, style = Stroke(width = (2.5f + i) * pulse.coerceAtMost(1.1f)))
            }

            // rotating outer ticks
            rotate(spin, c) {
                for (i in 0 until 72) {
                    val a = Math.toRadians(i * 5.0)
                    val inner = if (i % 6 == 0) r * 0.88f else r * 0.93f
                    drawLine(
                        color = if (i % 6 == 0) LiquidGold.copy(alpha = 0.9f) else Starburst.copy(alpha = 0.35f),
                        start = Offset(c.x + inner * cos(a).toFloat(), c.y + inner * sin(a).toFloat()),
                        end = Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat()),
                        strokeWidth = if (i % 6 == 0) 2.5f else 1f
                    )
                }
            }

            // counter-rotating sacred hexagram-ish
            rotate(counterSpin, c) {
                for (i in 0 until 6) {
                    val a1 = Math.toRadians(i * 60.0 - 90.0)
                    val a2 = Math.toRadians((i + 2) * 60.0 - 90.0)
                    drawLine(
                        brush = Brush.linearGradient(listOf(HotPink, RadioCyan)),
                        start = Offset(c.x + r * 0.55f * cos(a1).toFloat(), c.y + r * 0.55f * sin(a1).toFloat()),
                        end = Offset(c.x + r * 0.55f * cos(a2).toFloat(), c.y + r * 0.55f * sin(a2).toFloat()),
                        strokeWidth = 1.8f
                    )
                }
            }

            // 12 house spokes
            for (i in 0 until 12) {
                val a = Math.toRadians(i * 30.0 - 90.0)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(ElectricMagenta.copy(alpha = 0.15f), RadioCyan.copy(alpha = 0.6f))
                    ),
                    start = c,
                    end = Offset(c.x + r * 0.82f * cos(a).toFloat(), c.y + r * 0.82f * sin(a).toFloat()),
                    strokeWidth = 1.4f
                )
            }

            // Lagna beam
            if (lagna != null) {
                val la = Math.toRadians(lagna - 90.0)
                val le = Offset(c.x + r * 0.95f * cos(la).toFloat(), c.y + r * 0.95f * sin(la).toFloat())
                drawLine(LiquidGold, c, le, strokeWidth = 3.5f)
                drawCircle(LiquidGold, 12f * pulse, le)
                drawCircle(Starburst, 5f, le)
            }

            // planet jewels
            planets.entries.forEachIndexed { idx, (_, lon) ->
                val a = Math.toRadians(lon - 90.0)
                val pr = r * (0.42f + (idx % 5) * 0.07f)
                val p = Offset(c.x + pr * cos(a).toFloat(), c.y + pr * sin(a).toFloat())
                val col = listOf(
                    SolarFlare, Starburst, Color(0xFFFF4466), PhosphorLime,
                    LiquidGold, HotPink, RadioCyan, Amethyst, SolarOrange
                )[idx % 9]
                drawCircle(col.copy(alpha = 0.35f), 14f, p)
                drawCircle(col, 7f, p)
                drawCircle(Starburst.copy(alpha = 0.8f), 2.5f, p)
            }

            // core plasma
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Starburst.copy(alpha = 0.9f), LiquidGold, ElectricMagenta, Color.Transparent),
                    center = c,
                    radius = r * 0.22f * pulse
                ),
                radius = r * 0.22f * pulse,
                center = c
            )
        }

        // glyph ring (Compose text overlay)
        signs.forEachIndexed { i, glyph ->
            val ang = Math.toRadians(i * 30.0 - 90.0)
            val radFrac = 0.78f
            // approximate placement with offset fractions of size
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = glyph,
                    color = LiquidGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(shadow = Shadow(ElectricMagenta, blurRadius = 8f)),
                    modifier = Modifier.offset(
                        x = (kotlin.math.cos(ang) * (size.value * radFrac * 0.42f)).dp,
                        y = (kotlin.math.sin(ang) * (size.value * radFrac * 0.42f)).dp
                    )
                )
            }
        }
    }
}

@Composable
fun FloatingOrb(color: Color, modifier: Modifier = Modifier, diameter: Dp = 48.dp) {
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(2000 + (color.hashCode() % 800).coerceAtLeast(0)), RepeatMode.Reverse),
        label = "op"
    )
    Box(
        modifier
            .size(diameter)
            .shadow((10 * pulse).dp, CircleShape, ambientColor = color, spotColor = color)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(Starburst.copy(alpha = 0.9f), color, color.copy(alpha = 0.2f)))
            )
            .border(1.dp, Starburst.copy(alpha = 0.5f), CircleShape)
    )
}

@Composable
fun DecorDivider() {
    Canvas(Modifier.fillMaxWidth().height(20.dp).padding(vertical = 6.dp)) {
        val y = size.height / 2
        drawLine(
            brush = PrismBrush,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.5f
        )
        val mid = size.width / 2
        drawCircle(LiquidGold, 5f, Offset(mid, y))
        drawCircle(ElectricMagenta.copy(alpha = 0.5f), 10f, Offset(mid, y), style = Stroke(1f))
        drawCircle(RadioCyan, 3f, Offset(mid - 40f, y))
        drawCircle(HotPink, 3f, Offset(mid + 40f, y))
    }
}
