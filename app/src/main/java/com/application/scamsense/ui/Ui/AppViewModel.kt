package com.application.scamsense.ui.Ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.application.scamsense.AccessHelper
import com.application.scamsense.HistoryStore
import com.application.scamsense.Sensitivity
import com.application.scamsense.SettingsStore
import com.application.scamsense.classifier.FraudClassifier
import com.application.scamsense.classifier.OnnxFraudClassifier
import com.application.scamsense.model.AnalysisResult
import com.application.scamsense.model.ScamReport
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val settings = SettingsStore(application)

    // the real offline model (the old RuleBasedClassifier is no longer used here)
    private val classifier: FraudClassifier = OnnxFraudClassifier(application)

    var isAnalysing by mutableStateOf(false); private set
    var scanError by mutableStateOf<String?>(null); private set
    var currentResult by mutableStateOf<AnalysisResult?>(null); private set
    var currentSaved by mutableStateOf(false); private set

    // History is saved on the phone, so alerts that arrive while the app is closed show up too.
    val history = mutableStateListOf<AnalysisResult>().also { it.addAll(HistoryStore.load(application)) }
    val reports = mutableStateListOf<ScamReport>()

    // ---- real status and settings ----
    var listenerEnabled by mutableStateOf(AccessHelper.isListenerEnabled(application)); private set
    var alertsAllowed by mutableStateOf(AccessHelper.canPostAlerts(application)); private set
    var paused by mutableStateOf(settings.paused); private set
    var sensitivity by mutableStateOf(settings.sensitivity); private set
    var monitoredApps by mutableStateOf(settings.monitoredApps); private set
    var saveMessageText by mutableStateOf(settings.saveMessageText); private set
    var saveAlerts by mutableStateOf(settings.saveAlertsToHistory); private set

    /** True only when Android has given notification access AND protection is not paused. */
    val monitoringEnabled: Boolean get() = listenerEnabled && !paused

    val currentReported: Boolean
        get() = currentResult?.let { r -> reports.any { it.analysisId == r.id } } == true

    /** Call when the app comes back to the front (the user may have changed Android settings). */
    fun refreshStatus() {
        listenerEnabled = AccessHelper.isListenerEnabled(app)
        alertsAllowed = AccessHelper.canPostAlerts(app)
        reloadHistory()
    }

    fun reloadHistory() {
        val fresh = HistoryStore.load(app)
        history.clear()
        history.addAll(fresh)
    }

    fun updatePaused(value: Boolean) { paused = value; settings.paused = value }
    fun updateSensitivity(value: Sensitivity) { sensitivity = value; settings.sensitivity = value }
    fun updateSaveAlerts(value: Boolean) { saveAlerts = value; settings.saveAlertsToHistory = value }
    fun updateSaveMessageText(value: Boolean) { saveMessageText = value; settings.saveMessageText = value }

    fun setAppMonitored(pkg: String, on: Boolean) {
        val updated = monitoredApps.toMutableSet()
        if (on) updated.add(pkg) else updated.remove(pkg)
        monitoredApps = updated
        settings.monitoredApps = updated
    }

    // ---- scanning ----
    fun analyse(text: String, onDone: () -> Unit) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) { scanError = "Please paste a message first."; return }
        if (trimmed.length < 15) { scanError = "That message is very short. Paste the full text for a better check."; return }
        scanError = null
        isAnalysing = true
        viewModelScope.launch {
            classifier.analyse(trimmed)
                .onSuccess {
                    currentResult = it.copy(messageText = trimmed)
                    currentSaved = false
                    onDone()
                }
                .onFailure { scanError = "The analyser is unavailable right now. Please try again." }
            isAnalysing = false
        }
    }

    fun clearScanError() { scanError = null }

    fun saveCurrent() {
        val r = currentResult ?: return
        if (currentSaved) return
        val toSave = r.copy(messageText = if (saveMessageText) r.messageText else null)
        history.add(0, toSave)
        HistoryStore.add(app, toSave)
        currentSaved = true
    }

    /** Shows an alert's saved result on the result screen. Returns false if it is no longer in History. */
    fun openFromAlert(id: Long): Boolean {
        val item = HistoryStore.load(app).firstOrNull { it.id == id } ?: return false
        currentResult = item
        currentSaved = true
        return true
    }

    fun reportCurrent(reason: String) {
        val r = currentResult ?: return
        if (currentReported) return
        reports.add(0, ScamReport(analysisId = r.id, reason = reason))
    }

    fun deleteHistory(id: Long) {
        history.removeAll { it.id == id }
        HistoryStore.delete(app, id)
    }

    fun deleteReport(id: Long) { reports.removeAll { it.id == id } }

    fun updateNote(id: Long, note: String) {
        val idx = history.indexOfFirst { it.id == id }
        if (idx >= 0) history[idx] = history[idx].copy(note = note)
        HistoryStore.update(app, id) { it.copy(note = note) }
    }

    fun clearAllData() {
        history.clear()
        reports.clear()
        HistoryStore.clear(app)
        currentResult = null
        currentSaved = false
    }
}