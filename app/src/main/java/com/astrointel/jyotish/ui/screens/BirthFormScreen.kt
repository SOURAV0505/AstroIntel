package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.geo.PlaceDatabase
import com.astrointel.jyotish.domain.geo.PlaceEntry
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.ui.BirthFormState
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.ErrorBanner
import com.astrointel.jyotish.ui.components.GhostButton
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.LoadingOverlay
import com.astrointel.jyotish.ui.components.NeonButton
import com.astrointel.jyotish.ui.components.SectionTitle
import com.astrointel.jyotish.ui.components.SystemsBanner
import com.astrointel.jyotish.ui.descriptionRes
import com.astrointel.jyotish.ui.labelRes
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthFormScreen(
    form: BirthFormState,
    selectedTopics: Set<LifeTopic>,
    isLoading: Boolean,
    error: String?,
    onFormChange: ((BirthFormState) -> BirthFormState) -> Unit,
    onToggleTopic: (LifeTopic) -> Unit,
    onPlaceSelected: (PlaceEntry) -> Unit,
    onCompute: () -> Unit,
    onRectify: () -> Unit = {},
    onClearSample: () -> Unit = {},
    onRestoreSample: () -> Unit = {},
    onBack: () -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RadioCyan,
        unfocusedBorderColor = ElectricMagenta.copy(alpha = 0.4f),
        focusedLabelColor = RadioCyan,
        unfocusedLabelColor = TextMuted,
        cursorColor = LiquidGold,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    val suggestions = remember(form.placeQuery) {
        PlaceDatabase.search(form.placeQuery.ifBlank { form.placeName }, limit = 8)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMillis = remember(form.year, form.month, form.day) {
            runCatching {
                LocalDate.of(
                    form.year.toInt(),
                    form.month.toInt(),
                    form.day.toInt()
                ).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
            }.getOrElse { System.currentTimeMillis() }
        }
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            onFormChange { f ->
                                f.copy(
                                    year = date.year.toString(),
                                    month = date.monthValue.toString(),
                                    day = date.dayOfMonth.toString()
                                )
                            }
                        }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.action_ok), color = RadioCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextMuted)
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = form.hour.toIntOrNull()?.coerceIn(0, 23) ?: 10,
            initialMinute = form.minute.toIntOrNull()?.coerceIn(0, 59) ?: 30,
            is24Hour = true
        )
        DatePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onFormChange { f ->
                            f.copy(
                                hour = timeState.hour.toString(),
                                minute = timeState.minute.toString()
                            )
                        }
                        showTimePicker = false
                    }
                ) { Text(stringResource(R.string.action_ok), color = RadioCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextMuted)
                }
            }
        ) {
            Column(
                Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.birth_time_title), color = LiquidGold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                TimePicker(state = timeState)
            }
        }
    }

    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) {
            Text("← ${stringResource(R.string.action_back)}", color = RadioCyan)
        }
        Text(stringResource(R.string.birth_data_title), style = MaterialTheme.typography.headlineMedium, color = LiquidGold)
        Text(
            stringResource(R.string.birth_form_help),
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        SystemsBanner()
        Spacer(Modifier.height(12.dp))

        if (form.usingSample) {
            GlassCard {
                Text(stringResource(R.string.birth_sample_banner), color = SolarOrange, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                NeonButton(stringResource(R.string.birth_clear_form), onClick = onClearSample)
            }
            Spacer(Modifier.height(12.dp))
        } else if (form.placeName.isBlank()) {
            GhostButton(stringResource(R.string.birth_use_sample), onClick = onRestoreSample)
            Spacer(Modifier.height(12.dp))
        }

        GlassCard {
            SectionTitle(stringResource(R.string.birth_date_time))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val dateLabel = "${form.day.ifBlank { "—" }}/${form.month.ifBlank { "—" }}/${form.year.ifBlank { "—" }}"
                GhostButton(
                    stringResource(R.string.action_pick_date, dateLabel),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val timeLabel = "${form.hour.ifBlank { "--" }.padStart(2, '0')}:${form.minute.ifBlank { "--" }.padStart(2, '0')}"
                GhostButton(
                    stringResource(R.string.action_pick_time, timeLabel),
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.birth_type_values), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(form.day, stringResource(R.string.birth_day), KeyboardType.Number, Modifier.weight(1f), fieldColors) {
                    onFormChange { f -> f.copy(day = it) }
                }
                Field(form.month, stringResource(R.string.birth_month), KeyboardType.Number, Modifier.weight(1f), fieldColors) {
                    onFormChange { f -> f.copy(month = it) }
                }
                Field(form.year, stringResource(R.string.birth_year), KeyboardType.Number, Modifier.weight(1.2f), fieldColors) {
                    onFormChange { f -> f.copy(year = it) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(form.hour, stringResource(R.string.birth_hour), KeyboardType.Number, Modifier.weight(1f), fieldColors) {
                    onFormChange { f -> f.copy(hour = it) }
                }
                Field(form.minute, stringResource(R.string.birth_minute), KeyboardType.Number, Modifier.weight(1f), fieldColors) {
                    onFormChange { f -> f.copy(minute = it) }
                }
                Field(form.second, stringResource(R.string.birth_second), KeyboardType.Number, Modifier.weight(1f), fieldColors) {
                    onFormChange { f -> f.copy(second = it) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                    checked = form.preciseTime,
                    onCheckedChange = { checked -> onFormChange { f -> f.copy(preciseTime = checked) } },
                    colors = CheckboxDefaults.colors(checkedColor = RadioCyan)
                )
                Column {
                    Text(
                        if (form.preciseTime) {
                            stringResource(R.string.birth_time_precise)
                        } else {
                            stringResource(R.string.birth_time_approximate)
                        },
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (form.preciseTime) {
                            stringResource(R.string.birth_time_precise_help)
                        } else {
                            stringResource(R.string.birth_time_approximate_help)
                        },
                        color = if (form.preciseTime) PhosphorLime else SolarOrange,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.birth_place))
            Text(stringResource(R.string.birth_place_help), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            Field(
                form.placeQuery.ifBlank { form.placeName },
                stringResource(R.string.birth_search_city),
                KeyboardType.Text,
                Modifier.fillMaxWidth(),
                fieldColors
            ) { q -> onFormChange { f -> f.copy(placeQuery = q, placeName = q) } }

            val query = form.placeQuery.ifBlank { form.placeName }
            if (query.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                if (suggestions.isEmpty()) {
                    Text(stringResource(R.string.birth_place_none), color = SolarOrange, style = MaterialTheme.typography.bodyMedium)
                } else {
                    suggestions.forEach { place ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onPlaceSelected(place) }
                                .padding(vertical = 6.dp)
                        ) {
                            Text(place.displayLabel, color = PhosphorLime, fontWeight = FontWeight.SemiBold)
                            Text(
                                place.timezoneId,
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                if (form.placeName.isBlank()) {
                    stringResource(R.string.timezone_pick_city)
                } else {
                    stringResource(R.string.birth_selected_place, form.placeName)
                },
                color = RadioCyan,
                fontWeight = FontWeight.Medium
            )
            if (form.timezoneLabel.isNotBlank()) {
                Text(
                    stringResource(R.string.birth_time_zone, form.timezoneLabel),
                    color = LiquidGold,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = { onFormChange { f -> f.copy(showAdvancedPlace = !f.showAdvancedPlace) } }
            ) {
                Text(
                    if (form.showAdvancedPlace) {
                        stringResource(R.string.birth_hide_advanced)
                    } else {
                        stringResource(R.string.birth_show_advanced)
                    },
                    color = RadioCyan
                )
            }

            if (form.showAdvancedPlace) {
                Text(
                    stringResource(R.string.birth_advanced_help),
                    color = SolarOrange,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Field(
                    form.timezoneId,
                    stringResource(R.string.birth_advanced_iana),
                    KeyboardType.Text,
                    Modifier.fillMaxWidth(),
                    fieldColors
                ) { onFormChange { f -> f.copy(timezoneId = it) } }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(form.latitude, "Latitude", KeyboardType.Decimal, Modifier.weight(1f), fieldColors) {
                        onFormChange { f -> f.copy(latitude = it) }
                    }
                    Field(form.longitude, "Longitude", KeyboardType.Decimal, Modifier.weight(1f), fieldColors) {
                        onFormChange { f -> f.copy(longitude = it) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Field(
                    form.timezone,
                    stringResource(R.string.birth_advanced_offset),
                    KeyboardType.Decimal,
                    Modifier.fillMaxWidth(),
                    fieldColors
                ) { onFormChange { f -> f.copy(timezone = it) } }
            }

            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.birth_chart_style), color = TextMuted)
            Text(stringResource(R.string.chart_style_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChartStyle.entries.forEach { style ->
                    FilterChip(
                        selected = form.chartStyle == style,
                        onClick = { onFormChange { f -> f.copy(chartStyle = style) } },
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
            SectionTitle(stringResource(R.string.birth_topics))
            Text(stringResource(R.string.birth_topics_help), color = TextMuted)
            Spacer(Modifier.height(8.dp))
            LifeTopic.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { topic ->
                        FilterChip(
                            selected = topic in selectedTopics,
                            onClick = { onToggleTopic(topic) },
                            label = { Text(stringResource(topic.labelRes())) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RadioCyan.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary,
                                labelColor = TextMuted
                            )
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
            }
            selectedTopics.forEach { t ->
                Text(
                    "· ${stringResource(t.labelRes())}: ${stringResource(t.descriptionRes())}",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (LifeTopic.HEALTH in selectedTopics) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.birth_health_note),
                    color = SolarOrange,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            ErrorBanner(message = error, onRetry = onCompute)
        }

        if (isLoading) {
            Spacer(Modifier.height(16.dp))
            LoadingOverlay(stringResource(R.string.birth_computing))
        }

        Spacer(Modifier.height(20.dp))
        NeonButton(
            text = if (isLoading) stringResource(R.string.birth_computing) else stringResource(R.string.action_generate_reading),
            onClick = onCompute,
            enabled = !isLoading
        )
        Spacer(Modifier.height(10.dp))
        GhostButton(stringResource(R.string.birth_rectify), onClick = onRectify)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.birth_saved_privately),
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun Field(
    value: String,
    label: String,
    keyboard: KeyboardType,
    modifier: Modifier,
    colors: androidx.compose.material3.TextFieldColors,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = modifier.padding(vertical = 2.dp),
        colors = colors
    )
}
