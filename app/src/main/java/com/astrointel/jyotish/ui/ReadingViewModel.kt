package com.astrointel.jyotish.ui

import android.content.Context
import androidx.annotation.StringRes
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrointel.jyotish.R
import com.astrointel.jyotish.analytics.Analytics
import com.astrointel.jyotish.analytics.AnalyticsEvent
import com.astrointel.jyotish.core.error.ErrorMapper
import com.astrointel.jyotish.core.result.Result
import com.astrointel.jyotish.data.session.ChartSession
import com.astrointel.jyotish.domain.geo.PlaceEntry
import com.astrointel.jyotish.domain.geo.TimezoneResolver
import com.astrointel.jyotish.domain.model.AppLanguage
import com.astrointel.jyotish.domain.model.AppUiMode
import com.astrointel.jyotish.domain.model.BirthData
import com.astrointel.jyotish.domain.model.ChartBundle
import com.astrointel.jyotish.domain.model.ChartStyle
import com.astrointel.jyotish.domain.model.LifeTopic
import com.astrointel.jyotish.domain.model.TimePrecision
import com.astrointel.jyotish.domain.rectify.BirthTimeRectifier
import com.astrointel.jyotish.domain.repository.SavedChartSummary
import com.astrointel.jyotish.domain.repository.SettingsRepository
import com.astrointel.jyotish.domain.usecase.ComputeReadingUseCase
import com.astrointel.jyotish.domain.usecase.DeleteAllChartsUseCase
import com.astrointel.jyotish.domain.usecase.DeleteChartUseCase
import com.astrointel.jyotish.domain.usecase.LoadSavedChartUseCase
import com.astrointel.jyotish.domain.usecase.ObserveRecentChartsUseCase
import com.astrointel.jyotish.domain.usecase.SaveChartUseCase
import com.astrointel.jyotish.domain.usecase.ShareReadingFormatter
import com.astrointel.jyotish.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class BirthFormState(
    val year: String = "1990",
    val month: String = "5",
    val day: String = "15",
    val hour: String = "10",
    val minute: String = "30",
    val second: String = "0",
    val latitude: String = "28.6139",
    val longitude: String = "77.2090",
    val timezone: String = "5.5",
    val timezoneId: String = "Asia/Kolkata",
    val timezoneLabel: String = "Asia/Kolkata · UTC+5:30",
    val placeName: String = "New Delhi, India",
    val placeQuery: String = "",
    /** Safer default: approximate until user explicitly confirms hospital-grade time. */
    val preciseTime: Boolean = false,
    val chartStyle: ChartStyle = ChartStyle.NORTH,
    /** When false, hide lat/lon/tz fields to reduce form overwhelm. */
    val showAdvancedPlace: Boolean = false,
    /** True until the user edits or dismisses the Delhi example. */
    val usingSample: Boolean = true
) {
    fun withResolvedTimezone(): BirthFormState {
        val y = year.toIntOrNull() ?: return this
        val m = month.toIntOrNull() ?: return this
        val d = day.toIntOrNull() ?: return this
        val h = hour.toIntOrNull() ?: return this
        val min = minute.toIntOrNull() ?: return this
        val sec = second.toIntOrNull() ?: 0
        val fallback = timezone.toDoubleOrNull() ?: 0.0
        val resolved = TimezoneResolver.resolve(
            zoneId = timezoneId.ifBlank { null },
            year = y, month = m, day = d,
            hour = h, minute = min, second = sec,
            fallbackOffsetHours = fallback
        )
        return copy(
            timezone = TimezoneResolver.formatOffsetField(resolved.offsetHours),
            timezoneLabel = resolved.label
        )
    }
}

data class UiState(
    val form: BirthFormState = BirthFormState(),
    val selectedTopics: Set<LifeTopic> = setOf(LifeTopic.CAREER, LifeTopic.MARRIAGE),
    val isLoading: Boolean = false,
    val error: String? = null,
    val chart: ChartBundle? = null,
    val chartId: String? = null,
    val activeDetailTab: DetailTab = DetailTab.READING,
    val shareText: String? = null,
    val snackbar: String? = null,
    val rectifyLoading: Boolean = false,
    val rectifyResult: BirthTimeRectifier.Result? = null,
    val rectifyError: String? = null
)

enum class DetailTab(@StringRes val labelRes: Int) {
    READING(R.string.tab_reading),
    CHART(R.string.tab_chart),
    VARGAS(R.string.tab_vargas),
    DASHA(R.string.tab_dasha),
    KP(R.string.tab_kp),
    JAIMINI(R.string.tab_jaimini),
    NADI(R.string.tab_nadi),
    YOGAS(R.string.tab_yogas),
    TRANSITS(R.string.tab_transits)
}

@HiltViewModel
class ReadingViewModel @Inject constructor(
    private val computeReading: ComputeReadingUseCase,
    private val saveChart: SaveChartUseCase,
    private val loadSaved: LoadSavedChartUseCase,
    private val deleteChart: DeleteChartUseCase,
    private val deleteAllCharts: DeleteAllChartsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val observeRecent: ObserveRecentChartsUseCase,
    private val shareFormatter: ShareReadingFormatter,
    private val session: ChartSession,
    private val settingsRepository: SettingsRepository,
    private val analytics: Analytics,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val recentCharts: StateFlow<List<SavedChartSummary>> =
        observeRecent(50).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        analytics.track(AnalyticsEvent.AppOpen)
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                analytics.setEnabled(s.analyticsEnabled)
                _state.update { st ->
                    if (st.chart == null) {
                        st.copy(form = st.form.copy(chartStyle = s.defaultChartStyle))
                    } else st
                }
            }
        }
        // Restore in-memory session after process recreation within same process nav
        session.bundle.value?.let { bundle ->
            _state.update {
                it.copy(chart = bundle, chartId = session.currentId(), activeDetailTab = DetailTab.READING)
            }
        }
    }

    fun updateForm(transform: (BirthFormState) -> BirthFormState) {
        _state.update {
            it.copy(form = transform(it.form).copy(usingSample = false).withResolvedTimezone(), error = null)
        }
    }

    fun acknowledgeSample() {
        _state.update { it.copy(form = it.form.copy(usingSample = false)) }
    }

    fun clearToBlankForm() {
        _state.update { st ->
            st.copy(
                form = BirthFormState(
                    year = "",
                    month = "",
                    day = "",
                    hour = "",
                    minute = "",
                    second = "0",
                    latitude = "",
                    longitude = "",
                    timezone = "",
                    timezoneId = "",
                    timezoneLabel = "",
                    placeName = "",
                    placeQuery = "",
                    preciseTime = false,
                    chartStyle = st.form.chartStyle,
                    usingSample = false
                ),
                error = null
            )
        }
    }

    fun restoreSampleForm() {
        _state.update { st ->
            st.copy(form = BirthFormState(chartStyle = st.form.chartStyle, usingSample = true), error = null)
        }
    }

    fun applyPlace(place: PlaceEntry) {
        _state.update {
            val form = it.form.copy(
                placeName = place.displayLabel,
                placeQuery = place.displayLabel,
                latitude = "%.4f".format(place.latitude),
                longitude = "%.4f".format(place.longitude),
                timezoneId = place.timezoneId,
                timezone = TimezoneResolver.formatOffsetField(place.timezoneOffsetHours),
                usingSample = false
            ).withResolvedTimezone()
            it.copy(form = form, error = null)
        }
    }

    fun setBirthDate(year: Int, month: Int, day: Int) {
        updateForm { f ->
            f.copy(year = year.toString(), month = month.toString(), day = day.toString())
        }
    }

    fun setBirthTime(hour: Int, minute: Int) {
        updateForm { f ->
            f.copy(hour = hour.toString(), minute = minute.toString())
        }
    }

    fun toggleTopic(topic: LifeTopic) {
        _state.update {
            val next = it.selectedTopics.toMutableSet()
            if (!next.add(topic)) {
                if (next.size > 1) next.remove(topic)
            }
            it.copy(selectedTopics = next)
        }
    }

    fun setDetailTab(tab: DetailTab) {
        analytics.track(AnalyticsEvent.TabViewed(tab.name))
        _state.update { it.copy(activeDetailTab = tab) }
    }

    fun clearChart() {
        session.clear()
        _state.update {
            it.copy(chart = null, chartId = null, error = null, shareText = null)
        }
    }

    fun clearSnackbar() {
        _state.update { it.copy(snackbar = null) }
    }

    fun clearShare() {
        _state.update { it.copy(shareText = null) }
    }

    fun computeReading() {
        val form = _state.value.form
        val topics = _state.value.selectedTopics.toList()
        analytics.track(AnalyticsEvent.ReadingStarted(topics.size))
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val birth = form.toBirthData()
                when (val result = computeReading(birth, topics)) {
                    is Result.Success -> {
                        val data = result.data
                        when (val saved = saveChart(birth, topics, data.bundle)) {
                            is Result.Success -> {
                                session.set(saved.data, data.bundle)
                                analytics.track(
                                    AnalyticsEvent.ReadingCompleted(data.durationMs, data.engineLabel)
                                )
                                analytics.track(AnalyticsEvent.ChartSaved)
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        chart = data.bundle,
                                        chartId = saved.data,
                                        activeDetailTab = DetailTab.READING,
                                        snackbar = appContext.getString(R.string.snack_chart_saved)
                                    )
                                }
                            }
                            is Result.Error -> {
                                // Still show reading if save fails
                                session.set("ephemeral", data.bundle)
                                analytics.track(
                                    AnalyticsEvent.ReadingCompleted(data.durationMs, data.engineLabel)
                                )
                                analytics.track(AnalyticsEvent.ErrorShown(saved.error.code))
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        chart = data.bundle,
                                        chartId = null,
                                        activeDetailTab = DetailTab.READING,
                                        snackbar = ErrorMapper.userMessage(saved.error)
                                    )
                                }
                            }
                        }
                    }
                    is Result.Error -> {
                        analytics.track(AnalyticsEvent.ErrorShown(result.error.code))
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = ErrorMapper.userMessage(result.error)
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                analytics.track(AnalyticsEvent.ErrorShown("validation"))
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: appContext.getString(R.string.error_invalid))
                }
            }
        }
    }

    fun openSavedChart(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = loadSaved(id)) {
                is Result.Success -> {
                    val (detail, bundle) = result.data
                    session.set(detail.summary.id, bundle)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            chart = bundle,
                            chartId = detail.summary.id,
                            form = detail.birth.toForm(),
                            selectedTopics = detail.topics.toSet(),
                            activeDetailTab = DetailTab.READING
                        )
                    }
                }
                is Result.Error -> {
                    analytics.track(AnalyticsEvent.ErrorShown(result.error.code))
                    _state.update {
                        it.copy(isLoading = false, error = ErrorMapper.userMessage(result.error))
                    }
                }
            }
        }
    }

    fun deleteSaved(id: String) {
        viewModelScope.launch {
            when (deleteChart(id)) {
                is Result.Success -> {
                    analytics.track(AnalyticsEvent.ChartDeleted)
                    if (_state.value.chartId == id) clearChart()
                    _state.update { it.copy(snackbar = appContext.getString(R.string.snack_chart_deleted)) }
                }
                is Result.Error -> {
                    _state.update { it.copy(snackbar = appContext.getString(R.string.snack_delete_failed)) }
                }
            }
        }
    }

    fun deleteAllSaved() {
        viewModelScope.launch {
            when (deleteAllCharts()) {
                is Result.Success -> {
                    analytics.track(AnalyticsEvent.ChartDeleted)
                    clearChart()
                    _state.update { it.copy(snackbar = appContext.getString(R.string.snack_charts_deleted)) }
                }
                is Result.Error -> {
                    _state.update { it.copy(snackbar = appContext.getString(R.string.snack_delete_failed)) }
                }
            }
        }
    }

    fun toggleFavoriteSaved(id: String, favorite: Boolean) {
        viewModelScope.launch { toggleFavorite(id, favorite) }
    }

    fun prepareShare() {
        val chart = _state.value.chart ?: return
        analytics.track(AnalyticsEvent.ShareTapped)
        _state.update { it.copy(shareText = shareFormatter.format(chart)) }
    }

    fun setAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAnalyticsEnabled(enabled)
            analytics.setEnabled(enabled)
        }
    }

    fun setDefaultChartStyle(style: ChartStyle) {
        viewModelScope.launch { settingsRepository.setDefaultChartStyle(style) }
    }

    fun setUiMode(mode: AppUiMode) {
        viewModelScope.launch { settingsRepository.setUiMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingComplete(true) }
    }

    fun acceptEngineDisclosure() {
        viewModelScope.launch { settingsRepository.setEngineDisclosureAccepted(true) }
    }

    fun runRectification(
        events: List<BirthTimeRectifier.LifeEvent>,
        windowMinutes: Int,
        stepMinutes: Int
    ) {
        viewModelScope.launch {
            _state.update { it.copy(rectifyLoading = true, rectifyError = null) }
            try {
                val birth = _state.value.form.toBirthData()
                val result = withContext(Dispatchers.Default) {
                    BirthTimeRectifier.scan(
                        base = birth,
                        events = events,
                        windowMinutes = windowMinutes,
                        stepMinutes = stepMinutes
                    )
                }
                _state.update {
                    it.copy(rectifyLoading = false, rectifyResult = result)
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        rectifyLoading = false,
                        rectifyError = e.message ?: appContext.getString(R.string.error_rectify)
                    )
                }
            }
        }
    }

    fun applyRectifiedCandidate(candidate: BirthTimeRectifier.Candidate) {
        updateForm { f ->
            f.copy(
                hour = candidate.hour.toString(),
                minute = candidate.minute.toString(),
                second = candidate.second.toString(),
                preciseTime = true
            )
        }
        _state.update {
            it.copy(snackbar = appContext.getString(R.string.snack_time_applied))
        }
    }

    private fun BirthFormState.toBirthData(): BirthData {
        fun reqInt(v: String, @Suppress("UNUSED_PARAMETER") name: String): Int =
            v.trim().toIntOrNull() ?: error(appContext.getString(R.string.error_invalid))
        fun reqDouble(v: String, @Suppress("UNUSED_PARAMETER") name: String): Double =
            v.trim().toDoubleOrNull() ?: error(appContext.getString(R.string.error_invalid))

        require(placeName.isNotBlank()) { appContext.getString(R.string.error_place) }

        val y = reqInt(year, "year").also {
            require(it in 1800..2100) { appContext.getString(R.string.error_year) }
        }
        val m = reqInt(month, "month").also { require(it in 1..12) { appContext.getString(R.string.error_month) } }
        val d = reqInt(day, "day").also { require(it in 1..31) { appContext.getString(R.string.error_day) } }
        val h = reqInt(hour, "hour").also { require(it in 0..23) { appContext.getString(R.string.error_hour) } }
        val min = reqInt(minute, "minute").also { require(it in 0..59) { appContext.getString(R.string.error_minute) } }
        val sec = reqInt(second, "second").also { require(it in 0..59) { appContext.getString(R.string.error_second) } }
        val lat = reqDouble(latitude, "latitude").also {
            require(it in -90.0..90.0) { appContext.getString(R.string.error_latitude) }
        }
        val lon = reqDouble(longitude, "longitude").also {
            require(it in -180.0..180.0) { appContext.getString(R.string.error_longitude) }
        }
        val tz = reqDouble(timezone, "timezone").also {
            require(it in -12.0..14.0) { appContext.getString(R.string.error_timezone) }
        }

        val zoneId = timezoneId.trim()
        val resolved = TimezoneResolver.resolve(
            zoneId = zoneId.ifBlank { null },
            year = y, month = m, day = d,
            hour = h, minute = min, second = sec,
            fallbackOffsetHours = tz
        )

        return BirthData(
            year = y,
            month = m,
            day = d,
            hour = h,
            minute = min,
            second = sec,
            latitude = lat,
            longitude = lon,
            timezoneOffsetHours = resolved.offsetHours,
            placeName = placeName.trim(),
            precision = if (preciseTime) TimePrecision.PRECISE else TimePrecision.APPROXIMATE,
            chartStyle = chartStyle,
            timezoneId = zoneId
        )
    }

    private fun BirthData.toForm() = BirthFormState(
        year = year.toString(),
        month = month.toString(),
        day = day.toString(),
        hour = hour.toString(),
        minute = minute.toString(),
        second = second.toString(),
        latitude = latitude.toString(),
        longitude = longitude.toString(),
        timezone = TimezoneResolver.formatOffsetField(timezoneOffsetHours),
        timezoneId = timezoneId,
        placeName = placeName,
        placeQuery = placeName,
        preciseTime = precision == TimePrecision.PRECISE,
        chartStyle = chartStyle,
        showAdvancedPlace = false,
        usingSample = false
    ).withResolvedTimezone()
}
