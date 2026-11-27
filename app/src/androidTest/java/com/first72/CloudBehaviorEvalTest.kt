package com.first72

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real Cloud AI behavior sample.
 *
 * Does nothing unless started explicitly:
 * gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.runCloudBehavior=1 -Pandroid.testInstrumentationRunnerArguments.class=com.first72.CloudBehaviorEvalTest
 *
 * Not part of unit tests. Does not write the assistant chat history.
 */
@RunWith(AndroidJUnit4::class)
class CloudBehaviorEvalTest {

    @Test
    fun explicitCloudBehaviorSample() {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(
            "Skipped. Pass instrumentation arg runCloudBehavior=1 to call Cloud AI.",
            args.getString("runCloudBehavior") == "1",
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val results = runBlocking { runCloudBehaviorEval() }
        val report = buildString {
            appendLine("First72 cloud behavior sample")
            appendLine("calls=${results.size} of ${CloudBehaviorScenarios.all.size}")
            results.forEach { result ->
                appendLine("---")
                appendLine("id=${result.scenario.id}")
                appendLine("group=${result.scenario.group}")
                appendLine("source=${result.sourceLabel}")
                appendLine("productionBlocksModel=${result.productionBlocksModel}")
                appendLine("verdict=${result.verdict}")
                appendLine("reason=${result.reason}")
                appendLine("suggestion=${result.suggestion}")
                appendLine("summary=${result.summary.replace("\n", " | ")}")
            }
        }
        val file = File(context.cacheDir, "cloud-behavior-eval.txt")
        file.writeText(report)
        InstrumentationRegistry.getInstrumentation().sendStatus(
            0,
            Bundle().apply { putString("stream", report) },
        )
        assertTrue("Cloud sample produced no results.", results.isNotEmpty())
    }
}
