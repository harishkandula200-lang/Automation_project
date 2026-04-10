package com.framework.steps;

import com.framework.config.ConfigManager;
import com.framework.pages.DashboardPage;
import com.framework.pages.LoginPage;
import com.framework.utils.ExcelUtils;
import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.Assertions;

import java.util.Map;

/**
 * LoginSteps — Step Definitions for Login.feature
 *
 * Design Rules:
 *  - Steps NEVER contain driver/Selenium calls directly
 *  - Steps delegate ALL UI interactions to Page Object methods
 *  - Steps use AssertJ for readable, informative assertion failures
 *  - Page Objects are instantiated fresh per step (stateless approach)
 *    OR shared via a ScenarioContext (stateful approach) — both shown here
 */
public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    // Page references — shared within same scenario via this class instance
    // Cucumber creates ONE instance of each step class per scenario (thread-safe)
    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    // ── Given Steps ───────────────────────────────────────────────────────────

    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheLoginPage() {
        log.info("STEP: User navigates to login page");
        loginPage = new LoginPage();
        loginPage.openPage(config.getAppUrl());
        Assertions.assertThat(loginPage.isLoginPageDisplayed())
            .as("Login page should be displayed after navigation")
            .isTrue();
    }

    @Given("the user is already logged in as {string}")
    public void theUserIsAlreadyLoggedIn(String userType) {
        log.info("STEP: Pre-condition — logging in as '{}'", userType);
        String username = config.get("app." + userType + ".username");
        String password = config.get("app.valid.password");

        loginPage   = new LoginPage();
        dashboardPage = loginPage
            .openPage(config.getAppUrl())
            .login(username, password);

        Assertions.assertThat(dashboardPage.isDashboardLoaded())
            .as("Dashboard should load after pre-login as " + userType)
            .isTrue();
    }

    // ── When Steps ────────────────────────────────────────────────────────────

    @When("the user enters valid credentials")
    public void theUserEntersValidCredentials() {
        log.info("STEP: Entering valid credentials");
        dashboardPage = loginPage.login(
            config.get("app.valid.username"),
            config.get("app.valid.password")
        );
    }

    @When("the user enters username {string} and password {string}")
    public void theUserEntersUsernameAndPassword(String username, String password) {
        log.info("STEP: Entering username='{}' and password", username);
        dashboardPage = loginPage.login(username, password);
    }

    @When("the user attempts login with username {string} and password {string}")
    public void theUserAttemptsLoginWithInvalidCredentials(String username, String password) {
        log.info("STEP: Attempting login with username='{}'", username);
        loginPage = loginPage.loginExpectingFailure(username, password);
    }

    @When("the user enters only the username {string}")
    public void theUserEntersOnlyUsername(String username) {
        loginPage.enterUsername(username)
                 .clickLoginButton();
    }

    @When("the user submits empty credentials")
    public void theUserSubmitsEmptyCredentials() {
        log.info("STEP: Submitting empty login form");
        loginPage.clickLoginButton();
    }

    @When("the user logs in using data from Excel row {int}")
    public void theUserLogsInUsingExcelData(int rowIndex) {
        log.info("STEP: Logging in using Excel row {}", rowIndex);
        Map<String, String> testData = ExcelUtils.getRow("LoginData", rowIndex);

        String username = testData.get("username");
        String password = testData.get("password");
        String expected = testData.get("expectedResult");

        log.debug("Excel data — username: {}, expected: {}", username, expected);

        if ("success".equalsIgnoreCase(expected)) {
            dashboardPage = loginPage.login(username, password);
        } else {
            loginPage = loginPage.loginExpectingFailure(username, password);
        }
    }

    @When("the user clicks the login button")
    public void theUserClicksLoginButton() {
        loginPage.clickLoginButton();
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        log.info("STEP: Logging out");
        loginPage = dashboardPage.logout();
    }

    // ── Then Steps ────────────────────────────────────────────────────────────

    @Then("the user should be redirected to the inventory page")
    public void theUserShouldBeRedirectedToInventoryPage() {
        log.info("STEP: Verifying redirection to inventory page");
        Assertions.assertThat(dashboardPage.isDashboardLoaded())
            .as("Dashboard/Inventory page should be visible after successful login")
            .isTrue();

        Assertions.assertThat(dashboardPage.getCurrentUrl())
            .as("URL should contain 'inventory'")
            .contains("inventory");
    }

    @Then("the page title should be {string}")
    public void thePageTitleShouldBe(String expectedTitle) {
        Assertions.assertThat(dashboardPage.getDashboardTitle())
            .as("Dashboard page title should match")
            .isEqualTo(expectedTitle);
    }

    @Then("an error message {string} should be displayed")
    public void anErrorMessageShouldBeDisplayed(String expectedError) {
        log.info("STEP: Verifying error message: '{}'", expectedError);
        Assertions.assertThat(loginPage.isErrorDisplayed())
            .as("Error message container should be visible")
            .isTrue();

        Assertions.assertThat(loginPage.getErrorMessage())
            .as("Error message text should match expected")
            .containsIgnoringCase(expectedError);
    }

    @Then("the user should remain on the login page")
    public void theUserShouldRemainOnLoginPage() {
        Assertions.assertThat(loginPage.isLoginPageDisplayed())
            .as("User should still be on the login page")
            .isTrue();
        Assertions.assertThat(loginPage.getCurrentUrl())
            .as("URL should still be the login page URL")
            .doesNotContain("inventory");
    }

    @Then("the login page should be displayed again")
    public void theLoginPageShouldBeDisplayedAgain() {
        Assertions.assertThat(loginPage.isLoginPageDisplayed())
            .as("Login page should be shown after logout")
            .isTrue();
    }

    @Then("no error should be visible on the login page")
    public void noErrorShouldBeVisible() {
        Assertions.assertThat(loginPage.isErrorDisplayed())
            .as("No error message should be displayed for valid login attempt")
            .isFalse();
    }
}
