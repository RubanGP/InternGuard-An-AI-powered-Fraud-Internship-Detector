package com.application.scamsense

import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Test

/**
 * Checks the Kotlin tokenizer against the answer key made in Python.
 * Needs vocab.txt and golden_tests.json in app/src/test/resources/.
 */
class BertTokenizerTest {

    private fun resource(name: String) =
        javaClass.classLoader!!.getResourceAsStream(name)!!.bufferedReader()

    @Test
    fun tokenizerMatchesPython() {
        val tokenizer = BertTokenizer(resource("vocab.txt").readLines(), 256)
        val tests = JSONObject(resource("golden_tests.json").readText()).getJSONArray("tests")

        for (i in 0 until tests.length()) {
            val case = tests.getJSONObject(i)
            val a = case.getJSONArray("input_ids")
            val expected = LongArray(a.length()) { a.getLong(it) }
            val actual = tokenizer.encode(case.getString("text"))
            assertArrayEquals("case $i: ${case.getString("text").take(40)}", expected, actual)
        }
    }
}
