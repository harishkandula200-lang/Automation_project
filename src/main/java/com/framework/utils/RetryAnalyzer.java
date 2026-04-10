package com.framework.utils;

import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer — Automatic Retry for Flaky Tests
 *
 * Implements TestNG's IRetryAnalyzer to re-run a failed test up to N times
 * before marking it as a final failure.
 *
 * Attach to a runner via TestNG listener (RetryListener) — no annotation
 * needed on individual tests. The listener auto-assigns this to every method.
 *
 * Config: retry.count in config.properties (default = 1)
 *
 * Why retry?
 *   UI tests are inherently flaky due to timing, network, and rendering
 *   variability. One retry filters transient failures from real bugs.
 *   Do NOT set retry > 2 — it masks real issues.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRY_COUNT =
        ConfigManager.getInstance().getInt("retry.count", 1);

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            log.warn("⚠ RETRYING test: [{}] — Attempt {}/{} | Failure: {}",
                result.getName(),
                retryCount,
                MAX_RETRY_COUNT,
                result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown"
            );
            return true; // Signal TestNG to re-run the test
        }
        log.error("✗ FINAL FAILURE after {} retry attempt(s): [{}]",
            MAX_RETRY_COUNT, result.getName());
        return false; // No more retries — mark as failed
    }
}
