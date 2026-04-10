package com.framework.utils;

import com.framework.config.ConfigManager;
import com.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * WaitUtils — Centralized Explicit & Fluent Wait Utility
 *
 * Design principles:
 *  - NO implicit waits anywhere in the framework (set to 0 in DriverFactory)
 *  - All waits are explicit — predictable, readable, and debuggable
 *  - FluentWait used for polling-based conditions (dynamic elements, AJAX)
 *  - Timeouts loaded from config — no magic numbers in tests
 */
public final class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int WAIT_TIMEOUT = ConfigManager.getInstance().getExplicitWait();
    private static final int POLL_MS = ConfigManager.getInstance().getInt("polling.interval", 500);

    private WaitUtils() {}

    // ── WebDriverWait (standard explicit wait) ────────────────────────────────

    private static WebDriverWait getWait() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(WAIT_TIMEOUT));
    }

    private static WebDriverWait getWait(int timeoutSeconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds));
    }

    // ── FluentWait (polling-based, ignores intermediate exceptions) ───────────

    private static FluentWait<WebDriver> getFluentWait() {
        return new FluentWait<>(DriverManager.getDriver())
            .withTimeout(Duration.ofSeconds(WAIT_TIMEOUT))
            .pollingEvery(Duration.ofMillis(POLL_MS))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class)
            .ignoring(ElementClickInterceptedException.class);
    }

    // ── Visibility Waits ──────────────────────────────────────────────────────

    /**
     * Wait until element is visible in the DOM and not hidden.
     */
    public static WebElement waitForVisibility(WebElement element) {
        log.debug("Waiting for element visibility: {}", element);
        return getWait().until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForVisibility(By locator) {
        log.debug("Waiting for visibility of locator: {}", locator);
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisibility(WebElement element, int timeoutSeconds) {
        return getWait(timeoutSeconds).until(ExpectedConditions.visibilityOf(element));
    }

    public static List<WebElement> waitForVisibilityOfAll(By locator) {
        return getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ── Clickability Waits ────────────────────────────────────────────────────

    /**
     * Wait until element is visible AND enabled (ready to click).
     */
    public static WebElement waitForClickability(WebElement element) {
        log.debug("Waiting for element to be clickable");
        return getWait().until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement waitForClickability(By locator) {
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    // ── Presence Waits ────────────────────────────────────────────────────────

    /**
     * Wait until element is present in DOM (may be invisible/hidden).
     */
    public static WebElement waitForPresence(By locator) {
        log.debug("Waiting for element presence: {}", locator);
        return getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ── Invisibility / Disappearance Waits ───────────────────────────────────

    public static boolean waitForInvisibility(WebElement element) {
        log.debug("Waiting for element invisibility");
        return getWait().until(ExpectedConditions.invisibilityOf(element));
    }

    public static boolean waitForInvisibility(By locator) {
        return getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // ── Text / Attribute Waits ────────────────────────────────────────────────

    public static boolean waitForTextToBe(WebElement element, String text) {
        log.debug("Waiting for text '{}' in element", text);
        return getWait().until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    public static boolean waitForTextToContain(By locator, String partialText) {
        return getWait().until(ExpectedConditions.textToBePresentInElementLocated(locator, partialText));
    }

    public static boolean waitForAttributeToContain(WebElement element, String attribute, String value) {
        return getWait().until(
            ExpectedConditions.attributeContains(element, attribute, value)
        );
    }

    // ── URL / Title Waits ─────────────────────────────────────────────────────

    public static boolean waitForUrlToContain(String partialUrl) {
        log.debug("Waiting for URL to contain: {}", partialUrl);
        return getWait().until(ExpectedConditions.urlContains(partialUrl));
    }

    public static boolean waitForTitleToContain(String partialTitle) {
        return getWait().until(ExpectedConditions.titleContains(partialTitle));
    }

    // ── Fluent Wait for Dynamic/AJAX Elements ─────────────────────────────────

    /**
     * Fluent wait — polls every N ms, ignores transient exceptions.
     * Best for AJAX-heavy pages where elements appear intermittently.
     */
    public static WebElement fluentWaitForElement(By locator) {
        log.debug("Fluent wait for: {}", locator);
        return getFluentWait().until(driver -> driver.findElement(locator));
    }

    public static WebElement fluentWaitForVisibility(By locator) {
        return getFluentWait().until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    // ── Custom Condition Wait ─────────────────────────────────────────────────

    public static <T> T waitForCondition(ExpectedCondition<T> condition) {
        return getWait().until(condition);
    }

    public static <T> T waitForCondition(ExpectedCondition<T> condition, int timeoutSeconds) {
        return getWait(timeoutSeconds).until(condition);
    }

    // ── Hard Sleep (use sparingly — only when absolutely necessary) ───────────

    /**
     * Thread.sleep wrapper. Use ONLY as last resort (e.g., animation delays).
     * Always prefer explicit/fluent waits over this.
     */
    public static void hardWait(long milliseconds) {
        log.warn("Hard wait called for {}ms — consider replacing with explicit wait", milliseconds);
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted during hard wait", e);
        }
    }

    // ── Alert Waits ──────────────────────────────────────────────────────────

    public static Alert waitForAlert() {
        return getWait().until(ExpectedConditions.alertIsPresent());
    }

    // ── Frame Waits ───────────────────────────────────────────────────────────

    public static WebDriver waitForFrameByLocator(By locator) {
        return getWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }
}
