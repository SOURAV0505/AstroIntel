package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.repository.SavedChartSummary
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.EmptyState
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun LibraryScreen(
    charts: List<SavedChartSummary>,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onNewReading: () -> Unit = {},
    onBack: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    val topicNames = mapOf(
        com.astrointel.jyotish.domain.model.LifeTopic.CAREER to stringResource(R.string.topic_career),
        com.astrointel.jyotish.domain.model.LifeTopic.MARRIAGE to stringResource(R.string.topic_marriage),
        com.astrointel.jyotish.domain.model.LifeTopic.HEALTH to stringResource(R.string.topic_health),
        com.astrointel.jyotish.domain.model.LifeTopic.FINANCE to stringResource(R.string.topic_finance),
        com.astrointel.jyotish.domain.model.LifeTopic.CHILDREN to stringResource(R.string.topic_children),
        com.astrointel.jyotish.domain.model.LifeTopic.FOREIGN_TRAVEL to stringResource(R.string.topic_foreign_travel),
        com.astrointel.jyotish.domain.model.LifeTopic.SPIRITUAL to stringResource(R.string.topic_spiritual)
    )

    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← ${stringResource(R.string.action_back)}", color = RadioCyan) }
        Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineMedium, color = LiquidGold)
        Text(stringResource(R.string.library_help), color = TextMuted)
        Text(stringResource(R.string.library_recompute_note), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))

        if (charts.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.library_empty_title),
                body = stringResource(R.string.library_empty_body),
                actionLabel = stringResource(R.string.library_start_reading),
                onAction = onNewReading
            )
        } else {
            charts.forEach { chart ->
                GlassCard(Modifier.padding(bottom = 10.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpen(chart.id) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                            Text(chart.title, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(chart.birthLabel, color = RadioCyan, style = MaterialTheme.typography.bodyMedium)
                            chart.statusSummary?.let {
                                Text(it, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                chart.topics.joinToString { topicNames[it] ?: it.displayName },
                                color = PhosphorLime,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(chart.id, !chart.isFavorite) }) {
                            Icon(
                                imageVector = if (chart.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(R.string.favorite),
                                tint = if (chart.isFavorite) LiquidGold else TextMuted
                            )
                        }
                        IconButton(onClick = { pendingDelete = chart.id }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = TextMuted
                            )
                        }
                    }
                    if (pendingDelete == chart.id) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.library_delete_confirm),
                            color = SolarOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                onDelete(chart.id)
                                pendingDelete = null
                            }) {
                                Text(stringResource(R.string.confirm_delete), color = SolarOrange)
                            }
                            TextButton(onClick = { pendingDelete = null }) {
                                Text(stringResource(R.string.confirm_keep), color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
