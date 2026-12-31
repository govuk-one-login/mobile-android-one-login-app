package uk.gov.onelogin.utils

import androidx.test.filters.FlakyTest
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import uk.gov.logging.api.v3.Logger
import uk.gov.logging.impl.v3.LogcatLogger

class FlakyTestRule(
    private val retryCount: Int = 3,
    // Logcat only (no Crashlytics), always enabled so failed attempts show up in CI logs
    private val logger: Logger = LogcatLogger(enabled = true),
) : TestRule {
    override fun apply(base: Statement, description: Description): Statement {
        val isAnnotationEnabled =
            description
                .annotations
                .filterIsInstance(FlakyTest::class.java)
                .isNotEmpty()

        // Determine the actual allowed invocation count based on the FlakyTest annotation
        val actualAllowedInvocationCount =
            if (isAnnotationEnabled) {
                retryCount
            } else {
                1
            }

        return object : Statement() {
            override fun evaluate() {
                runWithRetries(
                    base = base,
                    testName = "${description.className}#${description.methodName}",
                    allowedInvocationCount = actualAllowedInvocationCount,
                )
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun runWithRetries(base: Statement, testName: String, allowedInvocationCount: Int) {
        val earlierFailures = mutableListOf<Throwable>()

        // Retry the test for the specified number of times
        for (attempt in 1..allowedInvocationCount) {
            try {
                base.evaluate()
                logPassAfterRetries(testName, attempt, allowedInvocationCount, earlierFailures)
                return
            } catch (t: Throwable) {
                handleFailedAttempt(t, testName, attempt, allowedInvocationCount, earlierFailures)
                earlierFailures.add(t)
            }
        }
    }

    // Logs every failed attempt, so failures that a retry hides are still visible. Rethrows on the
    // last attempt, with the earlier attempts attached so they appear in the test report.
    private fun handleFailedAttempt(
        failure: Throwable,
        testName: String,
        attempt: Int,
        allowedInvocationCount: Int,
        earlierFailures: List<Throwable>,
    ) {
        logger.error(TAG, "$testName failed on attempt $attempt/$allowedInvocationCount", failure)
        if (attempt == allowedInvocationCount) {
            earlierFailures.forEach { failure.addSuppressed(it) }
            throw failure
        }
    }

    private fun logPassAfterRetries(
        testName: String,
        attempt: Int,
        allowedInvocationCount: Int,
        earlierFailures: List<Throwable>,
    ) {
        if (earlierFailures.isNotEmpty()) {
            logger.warning(
                TAG,
                "$testName passed on attempt $attempt/$allowedInvocationCount " +
                    "after ${earlierFailures.size} failed attempt(s)",
            )
        }
    }

    private companion object {
        const val TAG = "FlakyTestRule"
    }
}
