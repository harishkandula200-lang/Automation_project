package com.framework.utils;

import com.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * JavaScriptUtils — JavaScript Executor Wrapper
 *
 * Use when:
 *  - Normal Selenium click fails (element behind overlay)
 *  - Scrolling to elements
 *  - Reading/writing element attributes directly
 *  - Checking page readiness state
 */
public final class JavaScriptUtils {

    private static final Logger log = LogManager.getLogger(JavaScriptUtils.class);

    private JavaScriptUtils() {}

    private static JavascriptExecutor getJS() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }

    // ── Click ─────────────────────────────────────────────────────────────────
    public static void clickViaJS(WebElement element) {
        log.debug("JS click on: {}", element);
        getJS().executeScript("arguments[0].click();", element);
    }

    // ── Scroll ────────────────────────────────────────────────────────────────
    public static void scrollToElement(WebElement element) {
        log.debug("Scrolling to element");
        getJS().executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
    }

    public static void scrollToTop() {
        getJS().executeScript("window.scrollTo(0, 0);");
    }

    public static void scrollToBottom() {
        getJS().executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public static void scrollByPixels(int x, int y) {
        getJS().executeScript("window.scrollBy(" + x + "," + y + ");");
    }

    // ── Input ─────────────────────────────────────────────────────────────────
    public static void setValueViaJS(WebElement element, String value) {
        getJS().executeScript("arguments[0].value=arguments[1];", element, value);
    }

    // ── Highlight (useful for debugging) ─────────────────────────────────────
    public static void highlightElement(WebElement element) {
        getJS().executeScript(
            "arguments[0].style.border='3px solid red'; " +
            "arguments[0].style.backgroundColor='yellow';", element
        );
    }

    // ── Page State ────────────────────────────────────────────────────────────
    public static boolean isPageReady() {
        return "complete".equals(
            getJS().executeScript("return document.readyState;")
        );
    }

    public static String getPageTitle() {
        return (String) getJS().executeScript("return document.title;");
    }

    // ── Attribute / DOM ───────────────────────────────────────────────────────
    public static String getAttribute(WebElement element, String attribute) {
        return (String) getJS().executeScript(
            "return arguments[0].getAttribute(arguments[1]);", element, attribute
        );
    }

    public static void removeAttribute(WebElement element, String attribute) {
        getJS().executeScript(
            "arguments[0].removeAttribute(arguments[1]);", element, attribute
        );
    }

    // ── Generic executor ──────────────────────────────────────────────────────
    public static Object executeScript(String script, Object... args) {
        return getJS().executeScript(script, args);
    }
}
