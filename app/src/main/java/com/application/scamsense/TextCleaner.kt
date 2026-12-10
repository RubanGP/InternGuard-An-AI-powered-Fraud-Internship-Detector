package com.application.scamsense

/**
 * Cleans a message before the model reads it. The model should judge the WORDS only, so links,
 * email addresses, phone numbers and placeholder tags are removed.
 *
 * These are the same rules the v3 model was trained with (the clean() function in the training
 * notebook). Keep the two in step: if you change one, change the other and retrain.
 */
object TextCleaner {
    private val EMAIL = Regex("""[\w.+-]+@[\w-]+(?:\.[\w-]+)+""")
    private val HOLDER = Regex("""<[A-Z_]+>|#URL_\w+#""")
    private val LINK = Regex(
        """(?i)\bhttps?://\S+|\bwww\.\S+|(?<![@\w.-])(?:[a-z0-9-]+\.)+(?:com|in|org|net|io|me|gle|ly|co|app|dev|edu|gov|be|tv|to|xyz|info|link)\b(?:/\S*)?"""
    )
    private val PHONE = Regex("""(?<!\d)(?:\+?91[\s-]?)?[6-9]\d{4}[\s-]?\d{5}(?!\d)|(?<!\d)\d{10,}(?!\d)""")
    private val SPACES = Regex("""\s+""")

    fun clean(text: String): String {
        var t = text
        for (rx in listOf(EMAIL, HOLDER, LINK, PHONE)) t = rx.replace(t, " ")
        return SPACES.replace(t, " ").trim()
    }
}