package com.application.scamsense

import android.content.Context
import com.application.scamsense.model.AnalysisResult
import com.application.scamsense.model.Indicator
import com.application.scamsense.model.RiskLevel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Saves History on the phone as a small JSON file. Used by the screens and the notification service. */
object HistoryStore {
    private const val FILE = "history.json"
    private const val MAX_ITEMS = 500
    private val lock = Any()

    fun load(context: Context): List<AnalysisResult> = synchronized(lock) { readAll(context) }

    fun add(context: Context, item: AnalysisResult) {
        synchronized(lock) { writeAll(context, (listOf(item) + readAll(context)).take(MAX_ITEMS)) }
    }

    fun update(context: Context, id: Long, change: (AnalysisResult) -> AnalysisResult) {
        synchronized(lock) {
            writeAll(context, readAll(context).map { if (it.id == id) change(it) else it })
        }
    }

    fun delete(context: Context, id: Long) {
        synchronized(lock) { writeAll(context, readAll(context).filter { it.id != id }) }
    }

    fun clear(context: Context) {
        synchronized(lock) { File(context.filesDir, FILE).delete() }
    }

    private fun readAll(context: Context): List<AnalysisResult> {
        val file = File(context.filesDir, FILE)
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeAll(context: Context, items: List<AnalysisResult>) {
        val arr = JSONArray()
        items.forEach { arr.put(toJson(it)) }
        val tmp = File(context.filesDir, "$FILE.tmp")
        tmp.writeText(arr.toString())
        tmp.renameTo(File(context.filesDir, FILE))   // swap in only once fully written
    }

    private fun toJson(r: AnalysisResult): JSONObject {
        val indicators = JSONArray()
        r.indicators.forEach { indicators.put(JSONObject().put("t", it.title).put("e", it.explanation)) }
        return JSONObject()
            .put("id", r.id)
            .put("classification", r.classification)
            .put("riskLevel", r.riskLevel.name)
            .put("riskScore", r.riskScore)
            .put("indicators", indicators)
            .put("explanation", r.explanation)
            .put("nextSteps", JSONArray(r.nextSteps))
            .put("timestamp", r.timestamp)
            .put("messageText", r.messageText ?: JSONObject.NULL)
            .put("note", r.note)
            .put("source", r.source)
            .put("appName", r.appName ?: JSONObject.NULL)
            .put("userVerdict", r.userVerdict ?: JSONObject.NULL)
    }

    private fun JSONObject.stringOrNull(key: String): String? = if (isNull(key)) null else getString(key)

    private fun fromJson(o: JSONObject): AnalysisResult {
        val ind = o.getJSONArray("indicators")
        val steps = o.getJSONArray("nextSteps")
        return AnalysisResult(
            id = o.getLong("id"),
            classification = o.getString("classification"),
            riskLevel = RiskLevel.valueOf(o.getString("riskLevel")),
            riskScore = o.getInt("riskScore"),
            indicators = (0 until ind.length()).map {
                val i = ind.getJSONObject(it)
                Indicator(i.getString("t"), i.getString("e"))
            },
            explanation = o.getString("explanation"),
            nextSteps = (0 until steps.length()).map { steps.getString(it) },
            timestamp = o.getLong("timestamp"),
            messageText = o.stringOrNull("messageText"),
            note = o.optString("note", ""),
            source = o.optString("source", "scan"),
            appName = o.stringOrNull("appName"),
            userVerdict = o.stringOrNull("userVerdict")
        )
    }
}