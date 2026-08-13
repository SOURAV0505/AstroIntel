package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.rectify.BirthTimeRectifier
import com.astrointel.jyotish.ui.BirthFormState
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.LoadingOverlay
import com.astrointel.jyotish.ui.components.NeonButton
import com.astrointel.jyotish.ui.components.SectionTitle
import com.astrointel.jyotish.ui.labelRes
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun RectifyScreen(
    form: BirthFormState,
    isLoading: Boolean,
    result: BirthTimeRectifier.Result?,
    error: String?,
    onRun: (events: List<BirthTimeRectifier.LifeEvent>, windowMin: Int, stepMin: Int) -> Unit,
    onApply: (BirthTimeRectifier.Candidate) -> Unit,
    onBack: () -> Unit
) {
    var eventYear by remember { mutableStateOf("2015") }
    var eventTopic by remember { mutableStateOf(LifeTopic.CAREER) }
    var events by remember { mutableStateOf(listOf<BirthTimeRectifier.LifeEvent>()) }
    var window by remember { mutableStateOf("90") }
    var step by remember { mutableStateOf("5") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RadioCyan,
        unfocusedBorderColor = ElectricMagenta.copy(alpha = 0.4f),
        focusedLabelColor = RadioCyan,
        unfocusedLabelColor = TextMuted,
        cursorColor = LiquidGold,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← ${stringResource(R.string.action_back)}", color = RadioCyan) }
        Text(stringResource(R.string.rectify_title), style = MaterialTheme.typography.headlineMedium, color = LiquidGold)
        Text(stringResource(R.string.rectify_help), color = TextMuted)
        Spacer(Modifier.height(12.dp))

        GlassCard {
            SectionTitle(stringResource(R.string.rectify_base))
            Text(
                "${form.placeName.ifBlank { "—" }} · ${form.day}/${form.month}/${form.year} ${form.hour}:${form.minute}",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            if (form.timezoneLabel.isNotBlank()) {
                Text(form.timezoneLabel, color = RadioCyan, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.rectify_events))
            Text(stringResource(R.string.rectify_events_help), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = eventYear,
                onValueChange = { eventYear = it },
                label = { Text(stringResource(R.string.rectify_event_year)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LifeTopic.entries.take(4).forEach { t ->
                    FilterChip(
                        selected = eventTopic == t,
                        onClick = { eventTopic = t },
                        label = { Text(stringResource(t.labelRes()), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            NeonButton(
                text = stringResource(R.string.rectify_add_event),
                onClick = {
                    val y = eventYear.toIntOrNull()
                    if (y != null && y in 1900..2100) {
                        events = events + BirthTimeRectifier.LifeEvent(year = y, topic = eventTopic)
                    }
                }
            )
            events.forEach { e ->
                Text(
                    "• ${e.year} · ${stringResource(e.topic.labelRes())}",
                    color = PhosphorLime,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (events.isNotEmpty()) {
                TextButton(onClick = { events = emptyList() }) {
                    Text(stringResource(R.string.rectify_clear_events), color = TextMuted)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.rectify_window))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = window,
                    onValueChange = { window = it },
                    label = { Text(stringResource(R.string.rectify_window_min)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = step,
                    onValueChange = { step = it },
                    label = { Text(stringResource(R.string.rectify_step)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error, color = SolarOrange, fontWeight = FontWeight.SemiBold)
        }

        if (isLoading) {
            Spacer(Modifier.height(16.dp))
            LoadingOverlay(stringResource(R.string.rectify_scanning))
        }

        Spacer(Modifier.height(16.dp))
        NeonButton(
            text = if (isLoading) stringResource(R.string.rectify_scanning) else stringResource(R.string.rectify_run),
            onClick = {
                onRun(
                    events,
                    window.toIntOrNull() ?: 90,
                    step.toIntOrNull() ?: 5
                )
            },
            enabled = !isLoading
        )

        result?.let { r ->
            Spacer(Modifier.height(16.dp))
            GlassCard {
                SectionTitle(stringResource(R.string.rectify_candidates))
                Text(r.disclaimer, color = SolarOrange, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                r.candidates.forEach { c ->
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Text(
                            stringResource(
                                R.string.rectify_score,
                                BirthTimeRectifier.formatClock(c),
                                c.lagna.toString()
                            ),
                            color = LiquidGold,
                            fontWeight = FontWeight.Bold
                        )
                        c.notes.take(3).forEach {
                            Text("  $it", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = { onApply(c) }) {
                            Text(stringResource(R.string.rectify_use_time), color = PhosphorLime)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
