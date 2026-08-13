package com.astrointel.jyotish.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.astrointel.jyotish.BuildConfig
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.ganita.SwissEphemeris
import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.repository.SettingsRepository
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.GhostButton
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.SectionTitle
import com.astrointel.jyotish.ui.labelRes
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    onAnalyticsChange: (Boolean) -> Unit,
    onChartStyleChange: (ChartStyle) -> Unit,
    onUiModeChange: (AppUiMode) -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit = {},
    onDeleteAllCharts: () -> Unit = {},
    onOpenRectify: () -> Unit = {},
    onBack: () -> Unit
) {
    val settings by settingsRepository.settings.collectAsState(
        initial = com.astrointel.jyotish.domain.repository.UserSettings()
    )
    var confirmDelete by remember { mutableStateOf(false) }
    var showPrivacyWeb by remember { mutableStateOf(false) }
    var showTechnical by remember { mutableStateOf(false) }

    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← ${stringResource(R.string.action_back)}", color = RadioCyan) }
        Text(stringResource(R.string.nav_settings), style = MaterialTheme.typography.headlineMedium, color = LiquidGold)
        Spacer(Modifier.height(12.dp))

        GlassCard {
            SectionTitle(stringResource(R.string.settings_language))
            Text(stringResource(R.string.settings_language_help), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = settings.language == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_appearance))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.uiMode == AppUiMode.CALM,
                    onClick = { onUiModeChange(AppUiMode.CALM) },
                    label = { Text(stringResource(R.string.settings_calm_mode)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                        selectedLabelColor = TextPrimary,
                        labelColor = TextMuted
                    )
                )
                FilterChip(
                    selected = settings.uiMode == AppUiMode.COSMIC,
                    onClick = { onUiModeChange(AppUiMode.COSMIC) },
                    label = { Text(stringResource(R.string.settings_cosmic_mode)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                        selectedLabelColor = TextPrimary,
                        labelColor = TextMuted
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_tools))
            GhostButton(stringResource(R.string.cta_rectify), onClick = onOpenRectify)
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_account))
            Text(stringResource(R.string.settings_guest), color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.settings_guest_help), color = TextMuted)
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_privacy_security))
            Text(stringResource(R.string.privacy_summary), color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.settings_encryption), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_analytics), color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.settings_analytics_help), color = TextMuted)
                }
                Switch(
                    checked = settings.analyticsEnabled,
                    onCheckedChange = onAnalyticsChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = RadioCyan)
                )
            }
            Spacer(Modifier.height(12.dp))
            if (!confirmDelete) {
                GhostButton(stringResource(R.string.settings_delete_all), onClick = { confirmDelete = true })
            } else {
                Text(
                    stringResource(R.string.settings_delete_all_confirm),
                    color = SolarOrange,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                GhostButton(
                    stringResource(R.string.settings_delete_all_now),
                    onClick = {
                        onDeleteAllCharts()
                        confirmDelete = false
                    }
                )
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextMuted)
                }
            }
            Spacer(Modifier.height(8.dp))
            GhostButton(
                stringResource(R.string.settings_privacy_policy),
                onClick = { showPrivacyWeb = !showPrivacyWeb }
            )
            if (showPrivacyWeb) {
                Spacer(Modifier.height(10.dp))
                PrivacyWebView()
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_chart_style))
            Text(stringResource(R.string.chart_style_help), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChartStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.defaultChartStyle == style,
                        onClick = { onChartStyleChange(style) },
                        label = { Text(stringResource(style.labelRes())) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_engine))
            Text(stringResource(R.string.settings_engine_body), color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.settings_license), color = SolarOrange, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showTechnical = !showTechnical }) {
                Text(
                    if (showTechnical) stringResource(R.string.settings_hide_technical)
                    else stringResource(R.string.settings_show_technical),
                    color = RadioCyan
                )
            }
            if (showTechnical) {
                Text(
                    "Swiss Ephemeris · ${SwissEphemeris.engineMode} · v${SwissEphemeris.version}",
                    color = TextMuted
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.settings_about))
            Text(stringResource(R.string.settings_version, "${BuildConfig.VERSION_NAME}"), color = TextPrimary)
            Text(stringResource(R.string.settings_about_body), color = TextMuted)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.settings_free), color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.medical_disclaimer), color = TextMuted)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PrivacyWebView() {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp),
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = false
                loadUrl("file:///android_asset/privacy_policy.html")
            }
        }
    )
}
