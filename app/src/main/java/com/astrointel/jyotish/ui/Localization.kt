package com.astrointel.jyotish.ui

import androidx.annotation.StringRes
import com.astrointel.jyotish.R
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.model.LifeTopic

@StringRes
fun LifeTopic.labelRes(): Int = when (this) {
    LifeTopic.CAREER -> R.string.topic_career
    LifeTopic.MARRIAGE -> R.string.topic_marriage
    LifeTopic.HEALTH -> R.string.topic_health
    LifeTopic.FINANCE -> R.string.topic_finance
    LifeTopic.CHILDREN -> R.string.topic_children
    LifeTopic.FOREIGN_TRAVEL -> R.string.topic_foreign_travel
    LifeTopic.SPIRITUAL -> R.string.topic_spiritual
}

@StringRes
fun ChartStyle.labelRes(): Int = when (this) {
    ChartStyle.NORTH -> R.string.chart_north
    ChartStyle.SOUTH -> R.string.chart_south
    ChartStyle.EAST -> R.string.chart_east
}

@StringRes
fun LifeTopic.descriptionRes(): Int = when (this) {
    LifeTopic.CAREER -> R.string.topic_career_desc
    LifeTopic.MARRIAGE -> R.string.topic_marriage_desc
    LifeTopic.HEALTH -> R.string.topic_health_desc
    LifeTopic.FINANCE -> R.string.topic_finance_desc
    LifeTopic.CHILDREN -> R.string.topic_children_desc
    LifeTopic.FOREIGN_TRAVEL -> R.string.topic_foreign_travel_desc
    LifeTopic.SPIRITUAL -> R.string.topic_spiritual_desc
}

@StringRes
fun readingStatusRes(status: String): Int = when (status.lowercase()) {
    "strong" -> R.string.status_indicated
    "conditional" -> R.string.status_mixed
    else -> R.string.status_unclear
}

@StringRes
fun readingStatusHelpRes(status: String): Int = when (status.lowercase()) {
    "strong" -> R.string.status_indicated_help
    "conditional" -> R.string.status_mixed_help
    else -> R.string.status_unclear_help
}

fun humanStatusLabel(status: String): String = when (status.lowercase()) {
    "strong" -> "Indicated"
    "conditional" -> "Mixed"
    else -> "Unclear"
}
