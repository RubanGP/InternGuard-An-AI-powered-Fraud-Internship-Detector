package com.application.scamsense.model


enum class RiskLevel(val label: String) {
    LOW("Low Risk"),
    MEDIUM("Medium Risk"),
    HIGH("High Risk")
}

data class Indicator(val title: String, val explanation: String)


data class AnalysisResult(
    val id: Long = System.currentTimeMillis(),
    val classification: String,
    val riskLevel: RiskLevel,
    val riskScore: Int,                 // 0..100: the on-device model's confidence, not proof
    val indicators: List<Indicator>,
    val explanation: String,
    val nextSteps: List<String>,
    val timestamp: Long = System.currentTimeMillis(),
    val messageText: String? = null,
    val note: String = "",
    val source: String = "scan",        // "scan" (pasted by the user) or "alert" (from a notification)
    val appName: String? = null,        // for alerts: the app the message arrived in
    val userVerdict: String? = null     // null, or "not_scam" when the user says it was a false alarm
)

/** Stored separately from the prediction. A report is NOT a confirmed scam. */
data class ScamReport(
    val id: Long = System.currentTimeMillis(),
    val analysisId: Long,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Unreviewed"
)