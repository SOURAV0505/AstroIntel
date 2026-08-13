package com.astrointel.jyotish.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.astrointel.jyotish.domain.geo.TimezoneResolver
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.Rashi
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.ui.DetailTab
import com.astrointel.jyotish.ui.components.BulletList
import com.astrointel.jyotish.ui.components.ClassicalChartView
import com.astrointel.jyotish.ui.components.CosmicBackground
import com.astrointel.jyotish.ui.components.DharmaFooter
import com.astrointel.jyotish.ui.components.GlassCard
import com.astrointel.jyotish.ui.components.GlowText
import com.astrointel.jyotish.ui.components.LoadingOverlay
import com.astrointel.jyotish.ui.components.MaximalistZodiacMandala
import com.astrointel.jyotish.ui.components.SectionTitle
import com.astrointel.jyotish.ui.components.StatusChip
import com.astrointel.jyotish.ui.components.SystemsBanner
import com.astrointel.jyotish.ui.labelRes
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.PhosphorLime
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun ResultsScreen(
    chart: ChartBundle,
    activeTab: DetailTab,
    isLoading: Boolean = false,
    onTab: (DetailTab) -> Unit,
    onShare: () -> Unit = {},
    onBack: () -> Unit
) {
    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← ${stringResource(R.string.action_home)}", color = RadioCyan) }
            TextButton(onClick = onShare) { Text(stringResource(R.string.action_share), color = PhosphorLime) }
        }
        if (isLoading) {
            LoadingOverlay(stringResource(R.string.reading_opening_chart))
        }
        Text(
            stringResource(R.string.reading_title),
            style = MaterialTheme.typography.headlineMedium,
            color = LiquidGold,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${chart.birthData.placeName} · ${chart.birthData.day}/${chart.birthData.month}/${chart.birthData.year} " +
                "${"%02d".format(chart.birthData.hour)}:${"%02d".format(chart.birthData.minute)}",
            color = TextMuted
        )
        Text(
            stringResource(R.string.reading_rising, chart.lagnaRashi.displayName),
            color = RadioCyan,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            TimezoneResolver.describeBirth(chart.birthData),
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        SystemsBanner()
        Spacer(Modifier.height(8.dp))

        if (chart.birthData.precision == TimePrecision.APPROXIMATE) {
            GlassCard {
                Text(stringResource(R.string.reading_approximate_time), color = SolarOrange, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.reading_approximate_help),
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        GlassCard {
            Text(stringResource(R.string.reading_snapshot), color = LiquidGold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.reading_status_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.reading_lagna_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { onTab(tab) },
                    label = { Text(stringResource(tab.labelRes)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricMagenta.copy(alpha = 0.35f),
                        selectedLabelColor = TextPrimary,
                        labelColor = TextMuted
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        when (activeTab) {
            DetailTab.READING -> ReadingTab(chart)
            DetailTab.CHART -> ChartTab(chart)
            DetailTab.VARGAS -> VargasTab(chart)
            DetailTab.DASHA -> DashaTab(chart)
            DetailTab.KP -> KpTab(chart)
            DetailTab.JAIMINI -> JaiminiTab(chart)
            DetailTab.NADI -> NadiTab(chart)
            DetailTab.YOGAS -> YogasTab(chart)
            DetailTab.TRANSITS -> TransitsTab(chart)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun ReadingTab(chart: ChartBundle) {
    if (chart.readings.isEmpty()) {
        Text(stringResource(R.string.reading_no_topics), color = TextMuted)
        return
    }
    if (chart.readings.keys.any { it == LifeTopic.HEALTH }) {
        GlassCard(Modifier.padding(bottom = 12.dp)) {
            Text(stringResource(R.string.reading_health_boundary), color = SolarOrange, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.reading_health_help),
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    chart.readings.values.forEach { reading ->
        var showMethods by remember(reading.topic) { mutableStateOf(false) }
        GlassCard(Modifier.padding(bottom = 12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlowText(stringResource(reading.topic.labelRes()), LiquidGold, MaterialTheme.typography.titleLarge)
                StatusChip(reading.status)
            }
            if (reading.systemsAgree.isNotEmpty()) {
                Text(
                    stringResource(R.string.reading_methods_agree, reading.systemsAgree.joinToString()),
                    color = PhosphorLime,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(10.dp))
            SectionTitle(stringResource(R.string.reading_promise), PhosphorLime)
            BulletList(reading.promise)
            SectionTitle(stringResource(R.string.reading_obstacles), ElectricMagenta)
            BulletList(reading.obstacles)
            SectionTitle(stringResource(R.string.reading_timing), RadioCyan)
            BulletList(reading.timing)
            SectionTitle(stringResource(R.string.reading_remedies), LiquidGold)
            BulletList(reading.remedies)

            if (reading.systemSupports.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showMethods = !showMethods }) {
                    Text(
                        if (showMethods) stringResource(R.string.reading_method_hide)
                        else stringResource(R.string.reading_method_details),
                        color = RadioCyan
                    )
                }
                if (showMethods) {
                    Text(
                        stringResource(R.string.home_score_help),
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    reading.systemSupports.forEach { s ->
                        val lean = when {
                            s.score >= 0.65 -> stringResource(R.string.reading_lean_yes)
                            s.score >= 0.4 -> stringResource(R.string.reading_lean_mixed)
                            else -> stringResource(R.string.reading_lean_no)
                        }
                        Text(
                            "${s.system}: $lean",
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        s.notes.take(4).forEach {
                            Text("  · $it", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            DharmaFooter(reading.dharmaNote)
        }
    }
}

@Composable
private fun ChartTab(chart: ChartBundle) {
    GlassCard {
        SectionTitle(stringResource(R.string.chart_d1_title))
        Text(stringResource(R.string.reading_lagna_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        ClassicalChartView(
            style = chart.birthData.chartStyle,
            lagnaLon = chart.lagnaLongitude,
            planets = chart.planets
        )
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("${chart.birthData.chartStyle.name} · ${stringResource(R.string.tab_chart)}")
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            MaximalistZodiacMandala(
                size = 280.dp,
                lagna = chart.lagnaLongitude,
                planets = chart.planets.associate { it.planet.shortName to it.longitude }
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle(stringResource(R.string.chart_planets))
        chart.planets.forEach { p ->
            val retro = if (p.isRetrograde) " ℞" else ""
            Text(
                "${p.planet.displayName}$retro  ·  ${p.rashi.displayName} ${"%.2f".format(p.degreeInSign)}°  ·  " +
                    "H${p.house}  ·  ${p.nakshatraPada.nakshatra.displayName} p${p.nakshatraPada.pada}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle(stringResource(R.string.chart_houses))
        chart.houses.forEach { h ->
            Text(
                "H${h.house} · ${h.rashi.displayName} ${"%.2f".format(h.degreeInSign)}° · ${h.rashi.lord.displayName}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    if (chart.shadbala.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle("Shadbala")
            chart.shadbala.forEach { s ->
                Text(
                    "${s.planet.displayName}: ${"%.1f".format(s.total)} — ${s.notes.firstOrNull().orEmpty()}",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun VargasTab(chart: ChartBundle) {
    GlassCard(Modifier.padding(bottom = 10.dp)) {
        Text(stringResource(R.string.varga_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
    val order = listOf("D1", "D2", "D3", "D4", "D7", "D9", "D10", "D12", "D16", "D20", "D24", "D27", "D30", "D40", "D45", "D60")
    order.forEach { name ->
        val v = chart.vargas[name] ?: return@forEach
        GlassCard(Modifier.padding(bottom = 10.dp)) {
            SectionTitle(name)
            v.positions.values.sortedBy { it.planet.ordinal }.forEach { p ->
                Text(
                    "${p.planet.shortName} · ${p.rashi.displayName} ${"%.1f".format(p.degreeInSign)}°",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
    chart.ashtakavarga?.let { sav ->
        GlassCard {
            SectionTitle("Savashtakavarga")
            Rashi.entries.forEachIndexed { i, r ->
                Text(
                    "${r.displayName}: ${sav.sav[i]}",
                    color = if (sav.sav[i] >= 28) PhosphorLime else TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun DashaTab(chart: ChartBundle) {
    GlassCard {
        SectionTitle(stringResource(R.string.tab_dasha))
        Text(stringResource(R.string.dasha_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.dasha_maha), color = RadioCyan, fontWeight = FontWeight.SemiBold)
        chart.vimshottari.filter { it.level == "maha" }.take(9).forEach {
            Text(
                "${it.lord.displayName}: ${it.startLabel} → ${it.endLabel}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.dasha_antar), color = RadioCyan, fontWeight = FontWeight.SemiBold)
        chart.vimshottari.filter { it.level == "antar" }.take(18).forEach {
            Text(
                "${it.parentLord?.displayName}-${it.lord.displayName}: ${it.startLabel} → ${it.endLabel}",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    chart.jaimini?.let { j ->
        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle(stringResource(R.string.dasha_chara))
            j.charaDasha.take(12).forEach {
                Text(
                    "${it.sign.displayName}: ${it.startLabel} → ${it.endLabel}",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun KpTab(chart: ChartBundle) {
    GlassCard(Modifier.padding(bottom = 10.dp)) {
        Text(stringResource(R.string.kp_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
    GlassCard {
        SectionTitle(stringResource(R.string.tab_kp))
        chart.kpPlanets.forEach { row ->
            Text(
                "${row.planet.shortName} H${row.house} · SL ${row.signLord.shortName} · StL ${row.starLord.shortName} · Sub ${row.subLord.shortName} · ${row.nakshatra.displayName}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("KP cusps")
        chart.kpCusps.forEach { c ->
            Text(
                "H${c.house} ${"%.2f".format(c.longitude)}° · SL ${c.signLord.shortName} · StL ${c.starLord.shortName} · Sub ${c.subLord.shortName}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    if (chart.kpSignificators.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        GlassCard {
            SectionTitle("Significators")
            chart.kpSignificators.forEach { s ->
                Text(
                    "H${s.house}: ${fmt(s.byOccupation)} | ${fmt(s.byStarOfOccupant)} | ${fmt(s.byLordship)} | ${fmt(s.byStarOfLord)}",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

private fun fmt(planets: List<com.astrointel.jyotish.domain.model.Planet>): String =
    if (planets.isEmpty()) "—" else planets.joinToString(",") { it.shortName }

@Composable
private fun JaiminiTab(chart: ChartBundle) {
    val j = chart.jaimini
    if (j == null) {
        Text(stringResource(R.string.reading_no_topics), color = TextMuted)
        return
    }
    GlassCard(Modifier.padding(bottom = 10.dp)) {
        Text(stringResource(R.string.jaimini_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
    GlassCard {
        SectionTitle("Chara karakas")
        j.charaKarakas.forEach { (k, p) ->
            Text("${k.shortName} ${k.displayName}: ${p.displayName}", color = TextPrimary)
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Special padas")
        Text("Arudha Lagna (AL): ${j.arudhaLagnaSign.displayName}", color = PhosphorLime)
        Text("Upapada (UL): ${j.upapadaSign.displayName}", color = TextPrimary)
        Text("Karakamsha: ${j.karakamshaSign.displayName}", color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        j.arudhas.toSortedMap().forEach { (h, signIdx) ->
            Text("A$h → ${Rashi.fromIndex(signIdx).displayName}", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Rashi drishti")
        Rashi.entries.take(6).forEach { r ->
            val aspects = j.rashiDrishti[r].orEmpty().joinToString { it.displayName.take(3) }
            Text("${r.displayName} → $aspects", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Argala")
        j.argala.entries.take(6).forEach { (r, notes) ->
            Text(r.displayName, color = LiquidGold, fontWeight = FontWeight.SemiBold)
            notes.forEach { Text("  · $it", color = TextMuted, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun NadiTab(chart: ChartBundle) {
    val n = chart.nadi
    if (n == null) {
        Text(stringResource(R.string.reading_no_topics), color = TextMuted)
        return
    }
    GlassCard(Modifier.padding(bottom = 10.dp)) {
        Text(stringResource(R.string.nadi_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
    GlassCard {
        SectionTitle("Pushkara navamsa")
        if (n.pushkara.isEmpty()) Text("—", color = TextMuted)
        else Text(n.pushkara.joinToString { it.displayName }, color = PhosphorLime)
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Depositor chains")
        n.chains.forEach { c ->
            Text(
                c.steps.joinToString(" → ") { it.shortName },
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Interlinks")
        n.interlinks.take(24).forEach { link ->
            Text(
                "${link.a.shortName}–${link.b.shortName} (${link.kind}): ${link.note}",
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    GlassCard {
        SectionTitle("Nadi patterns")
        n.patterns.forEach { p ->
            val mark = if (p.present) "●" else "○"
            val color = if (p.present) PhosphorLime else TextMuted
            Text("$mark ${p.name}", color = color, fontWeight = FontWeight.SemiBold)
            Text(p.description, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(
                p.topics.joinToString { it.displayName },
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun YogasTab(chart: ChartBundle) {
    GlassCard(Modifier.padding(bottom = 10.dp)) {
        Text(stringResource(R.string.yogas_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
    GlassCard {
        SectionTitle(stringResource(R.string.tab_yogas))
        chart.yogas.forEach { y ->
            val mark = if (y.present) "●" else "○"
            val color = if (y.present) PhosphorLime else TextMuted
            Text("$mark ${y.name}", color = color, fontWeight = FontWeight.SemiBold)
            Text(y.description, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
            Text(y.strengthNote, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            if (y.bhangaNote.isNotBlank()) {
                Text("Bhanga: ${y.bhangaNote}", color = ElectricMagenta, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TransitsTab(chart: ChartBundle) {
    GlassCard {
        SectionTitle(stringResource(R.string.tab_transits))
        Text(stringResource(R.string.transits_help), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        if (chart.gochara.isEmpty()) {
            Text(stringResource(R.string.reading_no_topics), color = TextMuted)
        } else {
            chart.gochara.forEach { t ->
                Text(
                    "${t.planet.displayName} in ${t.transitRashi.displayName} · H${t.natalHouseFromLagna} from Lagna · H${t.natalHouseFromMoon} from Moon",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("  ${t.note}", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun LearningScreen(onBack: () -> Unit, onOpened: () -> Unit = {}) {
    androidx.compose.runtime.LaunchedEffect(Unit) { onOpened() }
    CosmicBackground(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← ${stringResource(R.string.action_back)}", color = RadioCyan) }
        Text(stringResource(R.string.learn_title), style = MaterialTheme.typography.headlineMedium, color = LiquidGold)
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_how_title), color = RadioCyan, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("1. ${stringResource(R.string.learn_how_1)}", color = TextPrimary)
            Text("2. ${stringResource(R.string.learn_how_2)}", color = TextPrimary)
            Text("3. ${stringResource(R.string.learn_how_3)}", color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_status_title), color = LiquidGold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.learn_status_body), color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_systems_title), color = RadioCyan, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.learn_para), color = TextPrimary)
            Text(stringResource(R.string.learn_jai), color = TextPrimary)
            Text(stringResource(R.string.learn_kp), color = TextPrimary)
            Text(stringResource(R.string.learn_nadi), color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_sidereal_title), color = LiquidGold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.learn_sidereal_body), color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_glossary_title), color = PhosphorLime, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.learn_gl_lagna), color = TextPrimary)
            Text(stringResource(R.string.learn_gl_dasha), color = TextPrimary)
            Text(stringResource(R.string.learn_gl_yoga), color = TextPrimary)
            Text(stringResource(R.string.learn_gl_varga), color = TextPrimary)
            Text(stringResource(R.string.learn_gl_house), color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(stringResource(R.string.learn_ethics_title), color = ElectricMagenta, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.learn_ethics_body), color = TextPrimary)
            DharmaFooter(stringResource(R.string.dharma_note))
        }
        Spacer(Modifier.height(32.dp))
    }
}
