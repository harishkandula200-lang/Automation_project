package com.framework.utils;

import com.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ElementUtils — Advanced Element Interaction Helpers
 *
 * Covers edge cases not handled by BasePage:
 *  - Stale element retry with re-location
 *  - Safe click (scroll + JS fallback)
 *  - Element existence check without throwing
 *  - Getting all text from a list of elements
 *  - Clearing and typing with keyboard simulation
 *  - Checking element CSS properties
 */
public final class ElementUtils {

    private static final Logger log = LogManager.getLogger(ElementUtils.class);
    private static final int STALE_RETRY_ATTEMPTS = 3;

    private ElementUtils() {}

    private static WebDriver driver() {
        return DriverManager.getDriver();
    }

    // ── Safe Click (scroll → normal → JS fallback) ────────────────────────────

    /**
     * Tries a normal click; if intercepted, scrolls to element and retries;
     * if still fails, uses JavaScript click as last resort.
     */
    public static void safeClick(WebElement element) {
        try {
            WaitUtils.waitForClickability(element).click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted, scrolling to element and retrying via JS");
            JavaScriptUtils.scrollToElement(element);
            JavaScriptUtils.clickViaJS(element);
        } catch (StaleElementReferenceException e) {
            log.warn("Stale element on click — element reference expired");
            throw e;
        }
    }

    public static void safeClick(By locator) {
        safeClick(WaitUtils.waitForClickability(locator));
    }

    // ── Stale Element Retry ───────────────────────────────────────────────────

    /**
     * Re-locates the element from DOM on StaleElementReferenceException.
     * Useful for elements inside tables or dynamic lists that re-render after actions.
     */
    public static WebElement retryOnStale(By locator) {
        int attempts = 0;
        while (attempts < STALE_RETRY_ATTEMPTS) {
            try {
                return driver().findElement(locator);
            } catch (StaleElementReferenceException e) {
                log.warn("Stale element, retrying ({}/{}): {}", ++attempts, STALE_RETRY_ATTEMPTS, locator);
                WaitUtils.hardWait(300);
            }
        }
        throw new StaleElementReferenceException(
            "Element still stale after " + STALE_RETRY_ATTEMPTS + " attempts: " + locator
        );
    }

    // ── Existence Checks (no exception thrown) ────────────────────────────────

    /**
     * Returns true if element exists in DOM right now (no waiting).
     * Use isVisible() for displayed check.
     */
    public static boolean isPresent(By locator) {
        return !driver().findElements(locator).isEmpty();
    }

    /**
     * Returns true if element exists AND is currently displayed.
     */
    public static boolean isVisible(By locator) {
        List<WebElement> elements = driver().findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    public static boolean isVisible(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Waits up to N seconds to see if an element appears.
     * Does NOT throw if element never appears — returns false instead.
     */
    public static boolean waitForVisibility(By locator, int timeoutSeconds) {
        try {
            new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ── Text Extraction ───────────────────────────────────────────────────────

    /**
     * Gets trimmed text from element; returns empty string on failure.
     */
    public static String getTextSafely(WebElement element) {
        try {
            return element.getText().trim();
        } catch (Exception e) {
            log.warn("Could not get text from element: {}", e.getMessage());
            return "";
        }
    }

    public static List<String> getTextFromAll(By locator) {
        return driver().findElements(locator).stream()
            .map(e -> e.getText().trim())
            .filter(t -> !t.isEmpty())
            .collect(Collectors.toList());
    }

    // ── Attribute Helpers ─────────────────────────────────────────────────────

    public static String getAttribute(By locator, String attribute) {
        return driver().findElement(locator).getAttribute(attribute);
    }

    public static String getCssValue(WebElement element, String property) {
        return element.getCssValue(property);
    }

    /**
     * Returns true if element has the given CSS class in its class attribute.
     */
    public static boolean hasClass(WebElement element, String cssClass) {
        String classes = element.getAttribute("class");
        return classes != null && classes.contains(cssClass);
    }

    // ── Keyboard Interactions ─────────────────────────────────────────────────

    /**
     * Selects all text in field (Ctrl+A) then types new value.
     * More reliable than .clear() for React / Angular inputs.
     */
    public static void selectAllAndType(WebElement element, String text) {
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        element.sendKeys(text);
    }

    public static void pressTab(WebElement element) {
        element.sendKeys(Keys.TAB);
    }

    public static void pressEnter(WebElement element) {
        element.sendKeys(Keys.ENTER);
    }

    public static void pressEscape() {
        new Actions(driver()).sendKeys(Keys.ESCAPE).perform();
    }

    // ── Dropdown Helpers ──────────────────────────────────────────────────────

    /**
     * Gets all visible options from a <select> dropdown as a list of strings.
     */
    public static List<String> getDropdownOptions(WebElement dropdown) {
        return dropdown.findElements(By.tagName("option")).stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    // ── Table Helpers ─────────────────────────────────────────────────────────

    /**
     * Reads an HTML table into a List of rows, where each row is a List of cell texts.
     * Assumes first row is the header.
     */
    public static List<List<String>> readTable(By tableLocator) {
        WebElement table = driver().findElement(tableLocator);
        return table.findElements(By.tagName("tr")).stream()
            .map(row -> row.findElements(By.xpath("td|th")).stream()
                .map(cell -> cell.getText().trim())
                .collect(Collectors.toList()))
            .collect(Collectors.toList());
    }
}
