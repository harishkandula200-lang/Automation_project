package com.framework.utils;

import com.framework.constants.FrameworkConstants;
import com.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtils — Screenshot Capture and Storage Utility
 *
 * Capabilities:
 *  - Capture screenshot to file (named by scenario + timestamp)
 *  - Return screenshot as byte[] for embedding in Cucumber reports
 *  - Auto-create screenshot directory if missing
 *  - Thread-safe (uses DriverManager.getDriver() per-thread)
 *
 * Integration:
 *  - Hooks.java calls captureScreenshotAsBytes() on scenario failure
 *  - Cucumber automatically embeds the bytes in the HTML report
 */
public final class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {}

    /**
     * Captures a screenshot and saves it to the screenshots directory.
     * Returns the absolute path of the saved file (useful for logging/reporting).
     *
     * @param scenarioName Human-readable name used in filename
     * @return absolute path of saved screenshot, or null if capture failed
     */
    public static String captureScreenshot(String scenarioName) {
        try {
            WebDriver driver = DriverManager.getDriver();
            TakesScreenshot ts = (TakesScreenshot) driver;
            byte[] screenshotBytes = ts.getScreenshotAs(OutputType.BYTES);

            String sanitizedName = sanitizeName(scenarioName);
            String timestamp     = LocalDateTime.now().format(FORMATTER);
            String fileName      = sanitizedName + "_" + timestamp + ".png";
            String fullPath      = FrameworkConstants.SCREENSHOT_DIR + fileName;

            ensureDirectoryExists(FrameworkConstants.SCREENSHOT_DIR);
            Files.write(Paths.get(fullPath), screenshotBytes);

            log.info("Screenshot saved: {}", fullPath);
            return new File(fullPath).getAbsolutePath();

        } catch (IOException e) {
            log.error("Failed to save screenshot to file: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            log.error("Screenshot capture failed: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures screenshot as byte array — for embedding directly into Cucumber report.
     * This avoids file I/O and is the recommended approach for report integration.
     *
     * @return screenshot bytes, or empty byte array if capture failed
     */
    public static byte[] captureScreenshotAsBytes() {
        try {
            WebDriver driver = DriverManager.getDriver();
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            log.debug("Screenshot captured as bytes ({} bytes)", bytes.length);
            return bytes;
        } catch (Exception e) {
            log.error("Failed to capture screenshot as bytes: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /**
     * Captures screenshot and returns as Base64 string — for HTML report embedding.
     */
    public static String captureScreenshotAsBase64() {
        try {
            WebDriver driver = DriverManager.getDriver();
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture screenshot as Base64: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * Captures screenshot AND saves to file AND returns bytes (for Extent + Cucumber).
     */
    public static byte[] captureAndSaveScreenshot(String scenarioName) {
        byte[] bytes = captureScreenshotAsBytes();
        if (bytes.length > 0) {
            saveScreenshotBytes(bytes, scenarioName);
        }
        return bytes;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static void saveScreenshotBytes(byte[] bytes, String scenarioName) {
        try {
            String sanitizedName = sanitizeName(scenarioName);
            String timestamp     = LocalDateTime.now().format(FORMATTER);
            String fileName      = sanitizedName + "_" + timestamp + ".png";
            String fullPath      = FrameworkConstants.SCREENSHOT_DIR + fileName;

            ensureDirectoryExists(FrameworkConstants.SCREENSHOT_DIR);
            Files.write(Paths.get(fullPath), bytes);
            log.info("Screenshot saved: {}", fullPath);
        } catch (IOException e) {
            log.error("Failed to save screenshot bytes to file: {}", e.getMessage(), e);
        }
    }

    private static void ensureDirectoryExists(String dirPath) {
        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
                log.debug("Screenshot directory created: {}", dirPath);
            } catch (IOException e) {
                log.error("Cannot create screenshot directory: {}", dirPath, e);
            }
        }
    }

    /**
     * Sanitizes scenario name for use as a filename.
     * Replaces spaces and special chars with underscores, caps at 60 chars.
     */
    private static String sanitizeName(String name) {
        if (name == null || name.isBlank()) return "unknown";
        return name.replaceAll("[^a-zA-Z0-9_-]", "_")
                   .replaceAll("_{2,}", "_")
                   .substring(0, Math.min(name.length(), 60));
    }
}
