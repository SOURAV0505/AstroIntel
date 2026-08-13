package com.astrointel.jyotish.data.session

import com.astrointel.jyotish.domain.model.ChartBundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory active reading session (survives navigation within process).
 * Persisted charts live in Room; this holds the last computed [ChartBundle].
 */
@Singleton
class ChartSession @Inject constructor() {
    private val _chartId = MutableStateFlow<String?>(null)
    private val _bundle = MutableStateFlow<ChartBundle?>(null)

    val chartId: StateFlow<String?> = _chartId.asStateFlow()
    val bundle: StateFlow<ChartBundle?> = _bundle.asStateFlow()

    fun set(chartId: String, bundle: ChartBundle) {
        _chartId.value = chartId
        _bundle.value = bundle
    }

    fun clear() {
        _chartId.value = null
        _bundle.value = null
    }

    fun current(): ChartBundle? = _bundle.value
    fun currentId(): String? = _chartId.value
}
