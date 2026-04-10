package com.framework.driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * DriverManager — ThreadLocal WebDriver Container
 *
 * Ensures each thread (parallel test) gets its own isolated WebDriver instance.
 * This is the backbone of thread-safety in parallel Cucumber/TestNG execution.
 *
 * Architecture Note:
 *   DriverManager  → holds the driver reference (ThreadLocal)
 *   DriverFactory  → creates the driver instance (browser-specific logic)
 *   Hooks          → orchestrates init/quit via DriverFactory
 */
public final class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    /*
     * ThreadLocal ensures each thread has its OWN WebDriver.
     * Without this, parallel tests would share a single driver → chaos.
     */
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    // Utility class — not instantiable
    private DriverManager() {}

    /**
     * Set the WebDriver for the current thread.
     * Called by DriverFactory after creating the browser instance.
     */
    public static void setDriver(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Cannot set a null WebDriver in DriverManager.");
        }
        driverThreadLocal.set(driver);
        log.debug("WebDriver set for thread: {}", Thread.currentThread().getName());
    }

    /**
     * Get the WebDriver for the current thread.
     * Called from BasePage, Hooks, Screenshot utilities etc.
     *
     * @throws IllegalStateException if driver is not initialized for this thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver is not initialized for thread: " + Thread.currentThread().getName() +
                ". Ensure @Before hook in Hooks.java ran successfully."
            );
        }
        return driver;
    }

    /**
     * Remove the WebDriver reference from ThreadLocal.
     * MUST be called in @After hook to prevent memory leaks in long test runs.
     */
    public static void removeDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
                log.debug("WebDriver quit for thread: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                log.warn("Exception while quitting WebDriver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove(); // Always remove to prevent memory leak
            }
        }
    }

    /**
     * Check if a driver exists for the current thread (null-safe).
     */
    public static boolean isDriverInitialized() {
        return driverThreadLocal.get() != null;
    }
}
