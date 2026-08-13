package com.astrointel.jyotish.analytics

/**
 * Privacy-first analytics. Never log birth date, place name, coordinates, or chart content.
 */
interface Analytics {
    fun setEnabled(enabled: Boolean)
    fun track(event: AnalyticsEvent)
}

sealed class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    data object AppOpen : AnalyticsEvent("app_open")
    data class ReadingStarted(val topicCount: Int) :
        AnalyticsEvent("reading_started", mapOf("topic_count" to topicCount.toString()))

    data class ReadingCompleted(val durationMs: Long, val engine: String) :
        AnalyticsEvent(
            "reading_completed",
            mapOf("duration_ms" to durationMs.toString(), "engine" to engine)
        )

    data class TabViewed(val tab: String) :
        AnalyticsEvent("tab_viewed", mapOf("tab" to tab))

    data object ChartSaved : AnalyticsEvent("chart_saved")
    data object ChartDeleted : AnalyticsEvent("chart_deleted")
    data object ShareTapped : AnalyticsEvent("share_tapped")
    data object LearningOpened : AnalyticsEvent("learning_opened")
    data class ErrorShown(val code: String) :
        AnalyticsEvent("error_shown", mapOf("code" to code))
}

class NoOpAnalytics : Analytics {
    @Volatile private var enabled: Boolean = false
    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    override fun track(event: AnalyticsEvent) {
        // intentional no-op; swap for Firebase/PostHog later
    }
}

/** Debug analytics that only logs event names in debug builds. */
class DebugAnalytics : Analytics {
    @Volatile private var enabled: Boolean = true
    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }

    override fun track(event: AnalyticsEvent) {
        if (!enabled) return
        com.astrointel.jyotish.core.logging.AppLog.d("analytics:${event.name} ${event.params}")
    }
}
