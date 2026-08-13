package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.GhostButton
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.NeonButton
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun OnboardingScreen(
    language: AppLanguage,
    uiMode: AppUiMode,
    onLanguageChange: (AppLanguage) -> Unit,
    onUiModeChange: (AppUiMode) -> Unit,
    onFinished: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val titles = listOf(R.string.onboarding_title_1, R.string.onboarding_title_2, R.string.onboarding_title_3)
    val bodies = listOf(R.string.onboarding_body_1, R.string.onboarding_body_2, R.string.onboarding_body_3)

    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinished) {
                Text(stringResource(R.string.onboarding_skip), color = TextMuted)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = LiquidGold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.onboarding_step, page + 1),
            color = RadioCyan,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(20.dp))
        GlassCard {
            Text(
                stringResource(titles[page]),
                color = LiquidGold,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(bodies[page]),
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (page == 0) {
            Spacer(Modifier.height(16.dp))
            GlassCard {
                Text(stringResource(R.string.language_prompt), color = LiquidGold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { option ->
                        FilterChip(
                            selected = language == option,
                            onClick = { onLanguageChange(option) },
                            label = { Text(option.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary,
                                labelColor = TextMuted
                            )
                        )
                    }
                }
            }
        }

        if (page == 2) {
            Spacer(Modifier.height(16.dp))
            GlassCard {
                Text(stringResource(R.string.onboarding_choose_look), color = LiquidGold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiMode == AppUiMode.CALM,
                        onClick = { onUiModeChange(AppUiMode.CALM) },
                        label = { Text(stringResource(R.string.settings_calm_mode)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        )
                    )
                    FilterChip(
                        selected = uiMode == AppUiMode.COSMIC,
                        onClick = { onUiModeChange(AppUiMode.COSMIC) },
                        label = { Text(stringResource(R.string.settings_cosmic_mode)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.home_free_private), color = TextMuted)
            }
        }

        Spacer(Modifier.height(28.dp))
        if (page < 2) {
            NeonButton(stringResource(R.string.onboarding_next), onClick = { page += 1 })
        } else {
            NeonButton(stringResource(R.string.onboarding_start), onClick = onFinished)
        }
        if (page > 0) {
            Spacer(Modifier.height(10.dp))
            GhostButton(stringResource(R.string.action_back), onClick = { page -= 1 })
        }
        Spacer(Modifier.height(32.dp))
    }
}
