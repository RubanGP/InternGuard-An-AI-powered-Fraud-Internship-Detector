package com.application.scamsense.classifier

import android.content.Context
import com.application.scamsense.ScamModel
import com.application.scamsense.model.AnalysisResult
import com.application.scamsense.model.RiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** The real, offline classifier. Plugs into the FraudClassifier interface the screens already use. */
class OnnxFraudClassifier(
    private val context: Context,
    private val detector: IndicatorDetector = IndicatorDetector()
) : FraudClassifier {

    override suspend fun analyse(text: String): Result<AnalysisResult> = withContext(Dispatchers.Default) {
        try {
            val probability = ScamModel.get(context).scamProbability(text)
            Result.success(ScamResults.fromScore(text, probability, detector = detector))
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }
}

/** Turns a model score (0 to 1) into the AnalysisResult the screens and alerts show. */
object ScamResults {

    fun fromScore(
        text: String,
        probability: Float,
        source: String = "scan",
        appName: String? = null,
        detector: IndicatorDetector = IndicatorDetector()
    ): AnalysisResult {
        val score = (probability * 100).roundToInt().coerceIn(0, 100)
        val level = when {
            probability >= 0.8f -> RiskLevel.HIGH
            probability >= 0.5f -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
        // the old regex rules now only explain the result; the model decides the risk level
        val found = detector.detect(text).map { it.indicator }

        val classification = when (level) {
            RiskLevel.HIGH -> "Very likely a scam"
            RiskLevel.MEDIUM -> "Possibly a scam"
            RiskLevel.LOW -> "No strong warning signs found"
        }
        val explanation = when (level) {
            RiskLevel.LOW ->
                "The on-device model did not find strong scam wording. This does not prove the message is genuine."
            else ->
                "The on-device model found wording that closely matches scam messages it learned from." +
                        (if (found.isNotEmpty()) " Specific warning signs are listed below." else "")
        } + " The score ($score%) is the model's confidence, not proof."

        val steps = when (level) {
            RiskLevel.HIGH -> listOf(
                "Do not pay any fee or share personal or bank details.",
                "Do not open links in the message.",
                "Verify the company on its official website or LinkedIn page.",
                "Report it, and talk to your placement cell."
            )
            RiskLevel.MEDIUM -> listOf(
                "Verify independently before replying.",
                "Contact the company through its official website, not the message.",
                "Never pay to secure an internship."
            )
            RiskLevel.LOW -> listOf(
                "Still verify the recruiter and company independently.",
                "Be careful if they later ask for money or documents."
            )
        }
        return AnalysisResult(
            classification = classification,
            riskLevel = level,
            riskScore = score,
            indicators = found,
            explanation = explanation,
            nextSteps = steps,
            source = source,
            appName = appName
        )
    }
}