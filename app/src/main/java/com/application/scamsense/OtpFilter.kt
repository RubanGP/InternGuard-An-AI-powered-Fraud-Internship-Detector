package com.application.scamsense

/**
 * Stopgap rule: the current model (v2) wrongly flags OTP and verification-code messages,
 * so the notification service skips them before they reach the model.
 *
 * Trade-off: a scam message that looks exactly like an OTP message would be skipped too.
 * Remove this once a retrained model (v3) handles OTP messages correctly.
 */
object OtpFilter {
    private val keyword = Regex(
        """\b(otp|one[- ]time (password|pin|code)|verification code|security code|login code|passcode)\b""",
        RegexOption.IGNORE_CASE
    )
    private val digits = Regex("""\b\d{4,8}\b""")

    fun looksLikeOtp(text: String): Boolean =
        text.length < 200 && keyword.containsMatchIn(text) && digits.containsMatchIn(text)
}