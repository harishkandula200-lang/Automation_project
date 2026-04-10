package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;

/**
 * LoginPage — SauceDemo Login Page Object
 *
 * URL: https://www.saucedemo.com/
 *
 * Locator strategies demonstrated (as per requirements):
 *  - @FindBy(id)           — username, password fields
 *  - @FindBy(name)         — username field (alternate)
 *  - @FindBy(css)          — login button, logo
 *  - @FindBy(xpath)        — error message, credentials hint
 *  - @FindBy(linkText)     — N/A on this page (used in NavigationPage)
 *  - By.* static methods   — used in specific methods for demonstration
 */
public class LoginPage extends BasePage {

    // ── Page Locators (using @FindBy — PageFactory managed) ──────────────────

    /** By ID — most reliable, always prefer when available */
    @FindBy(id = "user-name")
    private WebElement usernameField;

    /** By ID — password input */
    @FindBy(id = "password")
    private WebElement passwordField;

    /** By CSS Selector — login submit button */
    @FindBy(css = "input[data-test='login-button']")
    private WebElement loginButton;

    /** By CSS class — error message container */
    @FindBy(css = ".error-message-container")
    private WebElement errorMessageContainer;

    /** By XPath — error message text specifically */
    @FindBy(xpath = "//h3[@data-test='error']")
    private WebElement errorMessage;

    /** By CSS — the Swag Labs logo/title */
    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    /** By XPath with text predicate — locked user error link */
    @FindBy(xpath = "//button[contains(@class,'error-button')]")
    private WebElement errorDismissButton;

    /** By Name attribute — alternate locator for username */
    @FindBy(how = How.NAME, using = "user-name")
    private WebElement usernameByName;

    // Static By locators — used in dynamic scenarios or passed to utility methods
    public static final By USERNAME_LOCATOR      = By.id("user-name");
    public static final By PASSWORD_LOCATOR      = By.id("password");
    public static final By LOGIN_BTN_LOCATOR     = By.cssSelector("input[data-test='login-button']");
    public static final By ERROR_MSG_LOCATOR     = By.xpath("//h3[@data-test='error']");
    public static final By LOGIN_LOGO_LOCATOR    = By.cssSelector(".login_logo");
    public static final By CREDENTIALS_LOCATOR   = By.xpath("//div[@class='login_credentials_wrap-inner']");

    // ── Page Actions ──────────────────────────────────────────────────────────

    /**
     * Navigate to the login page.
     */
    public LoginPage openPage(String url) {
        log.info("Opening Login page: {}", url);
        navigateTo(url);
        waitForTitleToContain("Swag Labs");
        return this;
    }

    /**
     * Enter credentials and click login.
     * @return DashboardPage — represents navigating away from login
     */
    public DashboardPage login(String username, String password) {
        log.info("Attempting login with username: '{}'", username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return new DashboardPage();
    }

    /**
     * Attempt login expected to fail (stay on login page).
     */
    public LoginPage loginExpectingFailure(String username, String password) {
        log.info("Attempting login expected to fail with username: '{}'", username);
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return this;
    }

    public LoginPage enterUsername(String username) {
        log.debug("Entering username: '{}'", username);
        type(usernameField, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        log.debug("Entering password");
        type(passwordField, password);
        return this;
    }

    public LoginPage clickLoginButton() {
        log.debug("Clicking login button");
        click(loginButton);
        return this;
    }

    // ── Page State Checks ─────────────────────────────────────────────────────

    public boolean isLoginPageDisplayed() {
        boolean displayed = isDisplayed(loginLogo);
        log.debug("Login page displayed: {}", displayed);
        return displayed;
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        String msg = getText(errorMessage);
        log.warn("Login error shown: '{}'", msg);
        return msg;
    }

    public boolean isUsernameFieldEmpty() {
        return getAttributeValue(usernameField, "value").isEmpty();
    }

    public boolean isPasswordFieldEmpty() {
        return getAttributeValue(passwordField, "value").isEmpty();
    }

    public LoginPage dismissError() {
        if (isDisplayed(errorDismissButton)) {
            click(errorDismissButton);
        }
        return this;
    }

    /**
     * Demonstrates multi-locator fallback strategy from BasePage.
     * Tries CSS first, falls back to XPath, then ID.
     */
    public String getUsernameFieldPlaceholder() {
        WebElement field = findByMultipleLocators(
            By.cssSelector("input#user-name"),
            By.xpath("//input[@data-test='username']"),
            By.id("user-name")
        );
        return getAttributeValue(field, "placeholder");
    }

    public LoginPage clearUsernameField() {
        usernameField.clear();
        return this;
    }

    public LoginPage clearPasswordField() {
        passwordField.clear();
        return this;
    }

    public String getPageTitle() {
        return super.getPageTitle();
    }
}
