package com.application.scamsense

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import java.io.File
import java.nio.LongBuffer
import kotlin.math.exp
import com.application.scamsense.TextCleaner

/**
 * Runs the scam model fully offline.
 *
 * Needs two files in app/src/main/assets/:
 *   scam_model.onnx  (the model)
 *   vocab.txt        (the tokenizer dictionary)
 *
 * Creating this object loads the model (slow the first time, because the model
 * is copied out of the app package), so create it once and reuse it, and do not
 * create or call it on the main thread.
 */
class ScamClassifier(context: Context) : AutoCloseable {

    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val tokenizer: BertTokenizer

    init {
        // Copy the model out of the APK once, so ONNX Runtime can open it as a normal file.
        // Change MODEL_VERSION whenever you ship a new model file, so it gets copied again.
        val modelFile = File(context.filesDir, MODEL_FILE)
        val marker = File(context.filesDir, "$MODEL_FILE.version")
        if (!modelFile.exists() || !marker.exists() || marker.readText() != MODEL_VERSION) {
            context.assets.open(MODEL_FILE).use { input ->
                modelFile.outputStream().use { output -> input.copyTo(output, 1 shl 16) }
            }
            marker.writeText(MODEL_VERSION)
        }

        val options = OrtSession.SessionOptions()
        options.setIntraOpNumThreads(2)
        session = env.createSession(modelFile.absolutePath, options)

        val vocab = context.assets.open(VOCAB_FILE).bufferedReader().use { it.readLines() }
        tokenizer = BertTokenizer(vocab, MAX_LENGTH)
    }

    /** Returns the probability (0.0 to 1.0) that the text is a scam. */
    @Suppress("UNCHECKED_CAST")
    fun scamProbability(text: String): Float {
        val ids = tokenizer.encode(text)
        val cleaned = TextCleaner.clean(text)
        if (cleaned.length < 5) return 0f
        val mask = LongArray(ids.size) { 1L }
        val shape = longArrayOf(1, ids.size.toLong())

        OnnxTensor.createTensor(env, LongBuffer.wrap(ids), shape).use { idsTensor ->
            OnnxTensor.createTensor(env, LongBuffer.wrap(mask), shape).use { maskTensor ->
                val inputs = mapOf("input_ids" to idsTensor, "attention_mask" to maskTensor)
                session.run(inputs).use { result ->
                    val logits = (result[0].value as Array<FloatArray>)[0]
                    val m = maxOf(logits[0], logits[1])
                    val legit = exp(logits[0] - m)
                    val scam = exp(logits[1] - m)
                    return scam / (legit + scam)
                }
            }
        }
    }

    override fun close() {
        session.close()
    }

    companion object {
        private const val MODEL_FILE = "scam_model.onnx"
        private const val VOCAB_FILE = "vocab.txt"
        private const val MODEL_VERSION = "v3"
        private const val MAX_LENGTH = 256
    }
}