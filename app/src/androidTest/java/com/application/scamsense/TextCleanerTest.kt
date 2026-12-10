package com.application.scamsense

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Checks that the Kotlin cleaner gives exactly the same text as the Python clean() used in training.
 * Needs golden_tests.json (with a "cleaned" field) in app/src/test/resources/.
 */
class TextCleanerTest {

    @Test
    fun cleanerMatchesPython() {
        val json = javaClass.classLoader!!.getResourceAsStream("golden_tests.json")!!
            .bufferedReader().use { it.readText() }
        val tests = JSONObject(json).getJSONArray("tests")
        for (i in 0 until tests.length()) {
            val case = tests.getJSONObject(i)
            val text = case.getString("text")
            assertEquals("case $i: ${text.take(40)}", case.getString("cleaned"), TextCleaner.clean(text))
        }
    }
}