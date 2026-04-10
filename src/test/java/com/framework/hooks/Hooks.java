package com.framework.hooks;

import com.framework.config.ConfigManager;
import com.framework.driver.DriverFactory;
import com.framework.driver.DriverManager;
import com.framework.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hooks — Cucumber Lifecycle Event Handlers
 *
 * Execution order:
 *  @BeforeAll  → once before the entire test run
 *  @Before     → before every individual Scenario
 *  @After      → after every individual Scenario
 *  @AfterAll   → once after the entire test run
 *
 * Responsibilities:
 *  - Browser initialization / teardown
 *  - Screenshot capture on failure (embedded into Cucumber HTML report)
 *  - Scenario-level logging
 *  - Navigating to base URL before each test
 *
 * NOTE: Tagged hooks — use @Before("@Mobile") to target specific scenarios.
 */
public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    // ── Suite-Level Hooks ─────────────────────────────────────────────────────

    @BeforeAll
    public static void globalSetup() {
        log.info("╔══════════════════════════════════════════════════════╗");
        log.info("║       HYBRID BDD FRAMEWORK — TEST RUN STARTED        ║");
        log.info("╠══════════════════════════════════════════════════════╣");
        log.info("║  Browser : {}                                        ", config.getBrowser());
        log.info("║  Headless: {}                                        ", config.isHeadless());
        log.info("║  App URL : {}                                        ", config.getAppUrl());
        log.info("║  Env     : {}                                        ", config.get("app.env"));
        log.info("╚══════════════════════════════════════════════════════╝");
    }

    @AfterAll
    public static void globalTeardown() {
        log.info("╔══════════════════════════════════════════════════════╗");
        log.info("║       TEST RUN COMPLETED — All drivers released       ║");
        log.info("╚══════════════════════════════════════════════════════╝");
    }

    // ── Scenario-Level Hooks ──────────────────────────────────────────────────

    /**
     * Runs before EVERY scenario regardless of tags.
     * Order=1 means this runs first if multiple @Before hooks exist.
     */
    @Before(order = 1)
    public void scenarioSetup(Scenario scenario) {
        log.info("─────────────────────────────────────────────────────────");
        log.info("► STARTING SCENARIO: [{}]", scenario.getName());
        log.info("  Tags   : {}", scenario.getSourceTagNames());
        log.info("  Feature: {}", getFeatureName(scenario));
        log.info("─────────────────────────────────────────────────────────");

        // Initialise browser — stored in ThreadLocal via DriverManager
        DriverFactory.initDriver();

        // Navigate to the app URL
        DriverManager.getDriver().get(config.getAppUrl());
        log.debug("Navigated to: {}", config.getAppUrl());
    }

    /**
     * Runs after EVERY scenario. Handles screenshot on failure and driver cleanup.
     * Order=1 ensures screenshot is taken BEFORE driver quits (order 2).
     */
    @After(order = 2)
    public void captureFailureEvidence(Scenario scenario) {
        if (scenario.isFailed()) {
            log.warn("✗ SCENARIO FAILED: [{}]", scenario.getName());

            if (config.screenshotOnFailure() && DriverManager.isDriverInitialized()) {
                log.info("Capturing failure screenshot...");
                byte[] screenshotBytes = ScreenshotUtils.captureAndSaveScreenshot(scenario.getName());

                if (screenshotBytes.length > 0) {
                    // Embed screenshot into Cucumber HTML report — appears inline with the step
                    scenario.attach(screenshotBytes, "image/png", "FAILURE: " + scenario.getName());
                    log.info("Screenshot embedded in Cucumber report");
                }

                // Also log the current page URL and title for debugging
                try {
                    scenario.log("Failed URL  : " + DriverManager.getDriver().getCurrentUrl());
                    scenario.log("Page Title  : " + DriverManager.getDriver().getTitle());
                    scenario.log("Thread      : " + Thread.currentThread().getName());
                } catch (Exception e) {
                    log.warn("Could not capture page metadata after failure: {}", e.getMessage());
                }
            }
        } else {
            log.info("✓ SCENARIO PASSED: [{}]", scenario.getName());

            // Optional: screenshot on pass (controlled via config)
            if (config.getBoolean("screenshot.on.pass", false) && DriverManager.isDriverInitialized()) {
                byte[] passScreenshot = ScreenshotUtils.captureScreenshotAsBytes();
                if (passScreenshot.length > 0) {
                    scenario.attach(passScreenshot, "image/png", "PASS: " + scenario.getName());
                }
            }
        }
    }

    /**
     * Quits the driver. Order=1 runs AFTER order=2 (higher order = later execution).
     */
    @After(order = 1)
    public void driverTeardown(Scenario scenario) {
        log.debug("Tearing down driver for scenario: [{}]", scenario.getName());
        DriverManager.removeDriver(); // Quits browser + removes ThreadLocal reference
        log.info("─────────────────────────────────────────────────────────");
    }

    // ── Tagged Hooks (selectively applied) ────────────────────────────────────

    /**
     * Example: runs only for scenarios tagged @DataCleanup
     * Add your DB cleanup / API teardown logic here.
     */
    @After("@DataCleanup")
    public void cleanupTestData(Scenario scenario) {
        log.info("Performing data cleanup for scenario: {}", scenario.getName());
        // TODO: Add DB cleanup / API call to reset test data
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private String getFeatureName(Scenario scenario) {
        String uri = scenario.getUri().toString();
        return uri.substring(uri.lastIndexOf('/') + 1);
    }
}
