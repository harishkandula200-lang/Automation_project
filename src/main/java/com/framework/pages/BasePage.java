package com.framework.pages;

import com.framework.driver.DriverManager;
import com.framework.utils.JavaScriptUtils;
import com.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/**
 * BasePage — Abstract Base Class for all Page Objects
 *
 * Provides:
 *  - Common WebElement interaction methods (click, type, select, etc.)
 *  - Built-in explicit waits before every action
 *  - Logging for every action (searchable in logs per test)
 *  - PageFactory initialization for @FindBy annotations
 *  - Thread-safe driver access via DriverManager
 *
 * All page classes MUST extend BasePage.
 * Never call driver directly in step definitions — go through Page methods.
 */
public abstract class BasePage {

    protected final Logger log = LogManager.getLogger(this.getClass());

    protected BasePage() {
        // Initialise @FindBy annotations in subclasses
        PageFactory.initElements(DriverManager.getDriver(), this);
    }

    // ── Driver Access ─────────────────────────────────────────────────────────
    protected WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    public void navigateTo(String url) {
        log.info("Navigating to URL: {}", url);
        getDriver().get(url);
    }

    public String getCurrentUrl() {
        return getDriver().getCurrentUrl();
    }

    public String getPageTitle() {
        return getDriver().getTitle();
    }

    public void refreshPage() {
        log.debug("Refreshing page");
        getDriver().navigate().refresh();
    }

    public void navigateBack() {
        log.debug("Navigating back");
        getDriver().navigate().back();
    }

    // ── Click ─────────────────────────────────────────────────────────────────

    /**
     * Standard click — waits for clickability first.
     */
    protected void click(WebElement element) {
        log.debug("Clicking element: {}", getElementDescription(element));
        WaitUtils.waitForClickability(element).click();
    }

    protected void click(By locator) {
        log.debug("Clicking by locator: {}", locator);
        WaitUtils.waitForClickability(locator).click();
    }

    /**
     * JS click — fallback when normal click is intercepted by overlays.
     */
    protected void clickViaJS(WebElement element) {
        log.debug("JS-clicking element");
        WaitUtils.waitForVisibility(element);
        JavaScriptUtils.clickViaJS(element);
    }

    // ── Type / Input ──────────────────────────────────────────────────────────

    protected void type(WebElement element, String text) {
        log.debug("Typing '{}' into element: {}", text, getElementDescription(element));
        WaitUtils.waitForVisibility(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void type(By locator, String text) {
        WebElement element = WaitUtils.waitForVisibility(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Clears field and types char by char — for fields that don't respond to .clear().
     */
    protected void clearAndType(WebElement element, String text) {
        WaitUtils.waitForClickability(element);
        element.sendKeys(Keys.CONTROL + "a");
        element.sendKeys(Keys.DELETE);
        element.sendKeys(text);
    }

    protected void pressKey(WebElement element, Keys key) {
        WaitUtils.waitForVisibility(element);
        element.sendKeys(key);
    }

    // ── Get Text / Attribute ──────────────────────────────────────────────────

    protected String getText(WebElement element) {
        WaitUtils.waitForVisibility(element);
        String text = element.getText().trim();
        log.debug("Got text: '{}'", text);
        return text;
    }

    protected String getAttributeValue(WebElement element, String attribute) {
        WaitUtils.waitForVisibility(element);
        return element.getAttribute(attribute);
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isEnabled(WebElement element) {
        try {
            WaitUtils.waitForVisibility(element);
            return element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isSelected(WebElement element) {
        WaitUtils.waitForVisibility(element);
        return element.isSelected();
    }

    // ── Dropdown ──────────────────────────────────────────────────────────────

    protected void selectByVisibleText(WebElement dropdown, String visibleText) {
        log.debug("Selecting dropdown option by text: '{}'", visibleText);
        WaitUtils.waitForVisibility(dropdown);
        new Select(dropdown).selectByVisibleText(visibleText);
    }

    protected void selectByValue(WebElement dropdown, String value) {
        WaitUtils.waitForVisibility(dropdown);
        new Select(dropdown).selectByValue(value);
    }

    protected void selectByIndex(WebElement dropdown, int index) {
        WaitUtils.waitForVisibility(dropdown);
        new Select(dropdown).selectByIndex(index);
    }

    protected String getSelectedOption(WebElement dropdown) {
        WaitUtils.waitForVisibility(dropdown);
        return new Select(dropdown).getFirstSelectedOption().getText().trim();
    }

    // ── Element Lists ─────────────────────────────────────────────────────────

    protected List<WebElement> findElements(By locator) {
        return getDriver().findElements(locator);
    }

    protected List<String> getTextFromElements(List<WebElement> elements) {
        return elements.stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    protected int getElementCount(By locator) {
        return getDriver().findElements(locator).size();
    }

    // ── Hover / Actions ───────────────────────────────────────────────────────

    protected void hover(WebElement element) {
        log.debug("Hovering over element");
        WaitUtils.waitForVisibility(element);
        new Actions(getDriver()).moveToElement(element).perform();
    }

    protected void dragAndDrop(WebElement source, WebElement target) {
        log.debug("Drag and drop");
        new Actions(getDriver()).dragAndDrop(source, target).perform();
    }

    protected void doubleClick(WebElement element) {
        WaitUtils.waitForClickability(element);
        new Actions(getDriver()).doubleClick(element).perform();
    }

    protected void rightClick(WebElement element) {
        WaitUtils.waitForClickability(element);
        new Actions(getDriver()).contextClick(element).perform();
    }

    // ── Scroll ────────────────────────────────────────────────────────────────

    protected void scrollToElement(WebElement element) {
        JavaScriptUtils.scrollToElement(element);
    }

    protected void scrollToTop() {
        JavaScriptUtils.scrollToTop();
    }

    // ── Alerts ────────────────────────────────────────────────────────────────

    protected void acceptAlert() {
        WaitUtils.waitForAlert().accept();
    }

    protected void dismissAlert() {
        WaitUtils.waitForAlert().dismiss();
    }

    protected String getAlertText() {
        return WaitUtils.waitForAlert().getText();
    }

    // ── Windows / Tabs ────────────────────────────────────────────────────────

    protected void switchToNewWindow() {
        String currentHandle = getDriver().getWindowHandle();
        for (String handle : getDriver().getWindowHandles()) {
            if (!handle.equals(currentHandle)) {
                getDriver().switchTo().window(handle);
                break;
            }
        }
    }

    protected void closeCurrentWindowAndSwitchBack(String originalHandle) {
        getDriver().close();
        getDriver().switchTo().window(originalHandle);
    }

    // ── Frames ────────────────────────────────────────────────────────────────

    protected void switchToFrame(WebElement frameElement) {
        getDriver().switchTo().frame(frameElement);
    }

    protected void switchToDefaultContent() {
        getDriver().switchTo().defaultContent();
    }

    // ── Checkbox / Radio ──────────────────────────────────────────────────────

    protected void checkCheckbox(WebElement checkbox) {
        WaitUtils.waitForClickability(checkbox);
        if (!checkbox.isSelected()) checkbox.click();
    }

    protected void uncheckCheckbox(WebElement checkbox) {
        WaitUtils.waitForClickability(checkbox);
        if (checkbox.isSelected()) checkbox.click();
    }

    // ── Wait delegates (accessible from subclasses / steps) ──────────────────

    protected void waitForUrlToContain(String partialUrl) {
        WaitUtils.waitForUrlToContain(partialUrl);
    }

    protected void waitForTitleToContain(String title) {
        WaitUtils.waitForTitleToContain(title);
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private String getElementDescription(WebElement element) {
        try {
            return element.toString().replaceAll(".*->", "").replace("]", "").trim();
        } catch (Exception e) {
            return "unknown-element";
        }
    }

    /**
     * Find element using multiple fallback locators — returns first one that works.
     * Demonstrates multi-locator strategy from the requirements.
     */
    protected WebElement findByMultipleLocators(By... locators) {
        for (By locator : locators) {
            try {
                List<WebElement> elements = getDriver().findElements(locator);
                if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                    return elements.get(0);
                }
            } catch (Exception ignored) {}
        }
        throw new NoSuchElementException(
            "Element not found with any of the provided locators."
        );
    }
}
