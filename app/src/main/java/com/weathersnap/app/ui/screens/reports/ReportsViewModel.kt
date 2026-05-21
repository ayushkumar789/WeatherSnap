package com.weathersnap.app.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.app.data.repository.ReportRepository
import com.weathersnap.app.domain.model.Report
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: ReportRepository
) : ViewModel() {

    val reports: StateFlow<List<Report>> = repository.getAllReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Non-null while the delete confirmation dialog is visible.
    private val _pendingDeleteReport = MutableStateFlow<Report?>(null)
    val pendingDeleteReport: StateFlow<Report?> = _pendingDeleteReport.asStateFlow()

    fun requestDelete(report: Report) {
        _pendingDeleteReport.value = report
    }

    fun cancelDelete() {
        _pendingDeleteReport.value = null
    }

    fun confirmDelete() {
        val report = _pendingDeleteReport.value ?: return
        _pendingDeleteReport.value = null
        viewModelScope.launch {
            repository.deleteReport(report.id)
        }
    }
}
