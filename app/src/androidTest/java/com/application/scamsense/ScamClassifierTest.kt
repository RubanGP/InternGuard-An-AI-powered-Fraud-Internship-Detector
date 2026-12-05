package com.application.scamsense

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/**
 * Runs on an emulator or phone. Checks that the model inside the app gives the same
 * scam/legit answers as the Python version.
 * Needs golden_tests.json in app/src/androidTest/assets/.
 */
@RunWith(AndroidJUnit4::class)
class ScamClassifierTest {

    @Test
    fun scoresMatchPython() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val appContext = instrumentation.targetContext
        val json = instrumentation.context.assets.open("golden_tests.json")
            .bufferedReader().use { it.readText() }
        val tests = JSONObject(json).getJSONArray("tests")

        ScamClassifier(appContext).use { classifier ->
            for (i in 0 until tests.length()) {
                val case = tests.getJSONObject(i)
                val text = case.getString("text")
                val expected = case.getDouble("scam_prob").toFloat()
                val actual = classifier.scamProbability(text)
                val label = "case $i (${text.take(30)}): expected $expected, got $actual"

                // the decision must always agree; the exact number may differ a little
                assertEquals(label, expected >= 0.5f, actual >= 0.5f)
                assertTrue(label, abs(expected - actual) < 0.05f)
            }
        }
    }
}