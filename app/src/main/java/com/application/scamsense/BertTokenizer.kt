package com.application.scamsense
import java.text.Normalizer
import java.util.Locale

/**
 * BERT (uncased) WordPiece tokenizer, written to reproduce the Python tokenizer
 * used to train the model (distilbert-base-uncased).
 *
 * vocabLines: the lines of vocab.txt, in order (line number = token id).
 * maxLength: total tokens including [CLS] and [SEP] (the model was trained with 256).
 */
class BertTokenizer(vocabLines: List<String>, private val maxLength: Int = 256) {
    private val vocab = HashMap<String, Int>(vocabLines.size * 2)
    private val clsId: Int
    private val sepId: Int
    private val unkId: Int

    init {
        vocabLines.forEachIndexed { i, token -> vocab[token] = i }
        clsId = vocab.getValue("[CLS]")
        sepId = vocab.getValue("[SEP]")
        unkId = vocab.getValue("[UNK]")
    }

    /** Turns text into token ids: [CLS] ... [SEP], cut to maxLength. */
    fun encode(text: String): LongArray {
        val ids = ArrayList<Int>()
        ids.add(clsId)
        for (word in preTokenize(text)) {
            ids.addAll(wordPiece(word))
            if (ids.size >= maxLength - 1) break
        }
        val body = if (ids.size > maxLength - 1) ids.subList(0, maxLength - 1) else ids
        val out = LongArray(body.size + 1)
        for (i in body.indices) out[i] = body[i].toLong()
        out[body.size] = sepId.toLong()
        return out
    }

    // Splits one word into the longest known pieces (continuation pieces start with "##").
    private fun wordPiece(word: String): List<Int> {
        if (word.length > 100) return listOf(unkId)
        val pieces = ArrayList<Int>()
        var start = 0
        while (start < word.length) {
            var end = word.length
            var found = -1
            while (start < end) {
                val sub = (if (start > 0) "##" else "") + word.substring(start, end)
                val id = vocab[sub]
                if (id != null) {
                    found = id
                    break
                }
                end--
            }
            if (found == -1) return listOf(unkId) // one unknown piece makes the whole word [UNK]
            pieces.add(found)
            start = end
        }
        return pieces
    }

    private fun preTokenize(text: String): List<String> {
        // 1) drop control characters, normalise whitespace, put spaces around CJK characters
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            i += Character.charCount(cp)
            if (cp == 0 || cp == 0xFFFD || isControl(cp)) continue
            when {
                isWhitespace(cp) -> sb.append(' ')
                isCjk(cp) -> {
                    sb.append(' ')
                    sb.appendCodePoint(cp)
                    sb.append(' ')
                }
                else -> sb.appendCodePoint(cp)
            }
        }

        // 2) lowercase and strip accents
        val lowered = sb.toString().lowercase(Locale.ROOT)
        val clean = Normalizer.normalize(lowered, Normalizer.Form.NFD)
            .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }

        // 3) split on spaces; every punctuation character becomes its own word
        val words = ArrayList<String>()
        val cur = StringBuilder()
        fun flush() {
            if (cur.isNotEmpty()) {
                words.add(cur.toString())
                cur.setLength(0)
            }
        }
        var j = 0
        while (j < clean.length) {
            val cp = clean.codePointAt(j)
            j += Character.charCount(cp)
            when {
                cp == 32 -> flush()
                isPunctuation(cp) -> {
                    flush()
                    words.add(String(Character.toChars(cp)))
                }
                else -> cur.appendCodePoint(cp)
            }
        }
        flush()
        return words
    }

    private fun isWhitespace(cp: Int) =
        cp == 32 || cp == 9 || cp == 10 || cp == 13 ||
                Character.getType(cp) == Character.SPACE_SEPARATOR.toInt()

    private fun isControl(cp: Int): Boolean {
        if (cp == 9 || cp == 10 || cp == 13) return false
        val t = Character.getType(cp)
        return t == Character.CONTROL.toInt() || t == Character.FORMAT.toInt() ||
                t == Character.SURROGATE.toInt() || t == Character.PRIVATE_USE.toInt() ||
                t == Character.UNASSIGNED.toInt()
    }

    private fun isPunctuation(cp: Int): Boolean {
        if (cp in 33..47 || cp in 58..64 || cp in 91..96 || cp in 123..126) return true
        val t = Character.getType(cp)
        return t == Character.CONNECTOR_PUNCTUATION.toInt() ||
                t == Character.DASH_PUNCTUATION.toInt() ||
                t == Character.START_PUNCTUATION.toInt() ||
                t == Character.END_PUNCTUATION.toInt() ||
                t == Character.INITIAL_QUOTE_PUNCTUATION.toInt() ||
                t == Character.FINAL_QUOTE_PUNCTUATION.toInt() ||
                t == Character.OTHER_PUNCTUATION.toInt()
    }

    private fun isCjk(cp: Int) =
        cp in 0x4E00..0x9FFF || cp in 0x3400..0x4DBF || cp in 0x20000..0x2A6DF ||
                cp in 0x2A700..0x2B73F || cp in 0x2B740..0x2B81F || cp in 0x2B820..0x2CEAF ||
                cp in 0xF900..0xFAFF || cp in 0x2F800..0x2FA1F
}
