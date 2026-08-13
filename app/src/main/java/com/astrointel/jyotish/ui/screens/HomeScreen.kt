package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.repository.SavedChartSummary
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.DecorDivider
import com.astrointel.jyotish.ui.components.FloatingOrb
import com.astrointel.jyotish.ui.components.GhostButton
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.GlowText
import com.astrointel.jyotish.ui.components.MaximalistZodiacMandala
import com.astrointel.jyotish.ui.components.NeonButton
import com.astrointel.jyotish.ui.components.OrnateTitle
import com.astrointel.jyotish.ui.components.SystemsBanner
import com.astrointel.jyotish.ui.theme.Amethyst
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun HomeScreen(
    recent: List<SavedChartSummary> = emptyList(),
    language: AppLanguage = AppLanguage.ENGLISH,
    onLanguageChange: (AppLanguage) -> Unit = {},
    onSeriousReading: () -> Unit,
    onLearning: () -> Unit,
    onLibrary: () -> Unit = {},
    onRectify: () -> Unit = {},
    onOpenChart: (String) -> Unit = {}
) {
    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(12.dp))

        Box(Modifier.fillMaxWidth().height(28.dp)) {
            FloatingOrb(ElectricMagenta, Modifier.align(Alignment.CenterStart).offset(x = 8.dp), 14.dp)
            FloatingOrb(RadioCyan, Modifier.align(Alignment.CenterEnd).offset(x = (-8).dp), 12.dp)
        }

        OrnateTitle(stringResource(R.string.app_name).uppercase())
        Text(
            stringResource(R.string.tagline),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = RadioCyan,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.sp,
            fontSize = 13.sp,
            style = TextStyle(shadow = Shadow(RadioCyan, blurRadius = 12f))
        )
        Text(
            stringResource(R.string.not_entertainment),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            textAlign = TextAlign.Center,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            stringResource(R.string.language_prompt),
            color = LiquidGold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            AppLanguage.entries.forEach { option ->
                FilterChip(
                    selected = language == option,
                    onClick = { onLanguageChange(option) },
                    label = { Text(option.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                        selectedLabelColor = TextPrimary,
                        labelColor = TextMuted
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
        Text(
            stringResource(R.string.home_plain_summary),
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodyLarge
        )

        // Primary CTA above the fold — growth: activation before feature tourism
        NeonButton(stringResource(R.string.cta_serious_reading), onClick = onSeriousReading)
        Spacer(Modifier.height(10.dp))
        GhostButton(stringResource(R.string.cta_library), onClick = onLibrary)
        Spacer(Modifier.height(10.dp))
        GhostButton(stringResource(R.string.cta_rectify), onClick = onRectify)
        Spacer(Modifier.height(14.dp))

        Box(
            Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            MaximalistZodiacMandala(
                size = 220.dp,
                lagna = 45.0,
                planets = mapOf(
                    "Su" to 40.0, "Mo" to 120.0, "Ma" to 200.0,
                    "Me" to 55.0, "Ju" to 280.0, "Ve" to 95.0,
                    "Sa" to 310.0, "Ra" to 160.0, "Ke" to 340.0
                )
            )
        }

        SystemsBanner()
        Spacer(Modifier.height(12.dp))

        GlassCard {
            GlowText(stringResource(R.string.home_what_you_get).uppercase(), LiquidGold)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.home_what_you_get_body),
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniStat("4", stringResource(R.string.stat_methods), ElectricMagenta)
                MiniStat("D1–D60", stringResource(R.string.stat_charts), RadioCyan)
                MiniStat("✓", stringResource(R.string.stat_offline), PhosphorLime)
                MiniStat("0", stringResource(R.string.stat_ads), LiquidGold)
            }
        }

        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            GlassCard {
                GlowText(stringResource(R.string.home_recent_charts).uppercase(), LiquidGold)
                Spacer(Modifier.height(8.dp))
                recent.forEach { c ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChart(c.id) }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(c.title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(c.birthLabel, color = RadioCyan, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                GhostButton(stringResource(R.string.home_view_all), onClick = onLibrary)
            }
        } else {
            Spacer(Modifier.height(12.dp))
            GlassCard {
                GlowText(stringResource(R.string.home_first_chart).uppercase(), RadioCyan)
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.home_first_chart_body),
                    color = TextMuted
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(
                stringResource(R.string.home_reading_sections).uppercase(),
                color = LiquidGold,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing = 0.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.home_score_help),
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(Modifier.height(14.dp))
        GhostButton(stringResource(R.string.cta_learning), onClick = onLearning)

        Spacer(Modifier.height(18.dp))
        DecorDivider()
        Text(
            stringResource(R.string.home_free_private).uppercase(),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Amethyst,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.sp
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun MiniStat(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = color,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            style = TextStyle(shadow = Shadow(color, blurRadius = 10f))
        )
        Text(label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
    }
}
