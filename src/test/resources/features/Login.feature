# =============================================================================
# Feature  : User Authentication
# App      : SauceDemo (https://www.saucedemo.com)
# Coverage : Valid login, Invalid login, Locked user, Empty fields, Logout
# Tags     : @Smoke, @Regression, @Login
# =============================================================================

@Login @Regression
Feature: User Login and Authentication

  As a SauceDemo user
  I want to be able to log in with valid credentials
  So that I can access the products inventory

  Background:
    Given the user is on the SauceDemo login page

  # ---------------------------------------------------------------------------
  # Smoke Tests — Critical Path
  # ---------------------------------------------------------------------------

  @Smoke @Login
  Scenario: Successful login with valid credentials
    When the user enters valid credentials
    Then the user should be redirected to the inventory page
    And the page title should be "Products"

  @Smoke @Login
  Scenario: Successful login with explicit username and password
    When the user enters username "standard_user" and password "secret_sauce"
    Then the user should be redirected to the inventory page

  # ---------------------------------------------------------------------------
  # Negative Scenarios
  # ---------------------------------------------------------------------------

  @Login @Negative
  Scenario: Login fails with wrong password
    When the user attempts login with username "standard_user" and password "wrongpass"
    Then an error message "Username and password do not match" should be displayed
    And the user should remain on the login page

  @Login @Negative
  Scenario: Login fails with non-existent username
    When the user attempts login with username "unknown_user" and password "secret_sauce"
    Then an error message "Username and password do not match" should be displayed

  @Login @Negative
  Scenario: Login fails when username is missing
    When the user submits empty credentials
    Then an error message "Username is required" should be displayed
    And the user should remain on the login page

  @Login @Negative
  Scenario: Login fails for locked-out user
    When the user attempts login with username "locked_out_user" and password "secret_sauce"
    Then an error message "Sorry, this user has been locked out" should be displayed
    And the user should remain on the login page

  @Login @Negative
  Scenario: Login fails when password is missing
    When the user enters only the username "standard_user"
    Then an error message "Password is required" should be displayed

  # ---------------------------------------------------------------------------
  # Data-Driven Tests — Excel Source
  # ---------------------------------------------------------------------------

  @Login @DataDriven
  Scenario: Login attempt using Excel test data — row 0 (valid user)
    When the user logs in using data from Excel row 0
    Then the user should be redirected to the inventory page

  @Login @DataDriven
  Scenario: Login attempt using Excel test data — row 1 (invalid password)
    When the user logs in using data from Excel row 1
    Then an error message "Username and password do not match" should be displayed

  # ---------------------------------------------------------------------------
  # Scenario Outline — Parameterized (inline data table)
  # ---------------------------------------------------------------------------

  @Login @Outline
  Scenario Outline: Login validation for multiple user types
    When the user attempts login with username "<username>" and password "<password>"
    Then an error message "<expectedError>" should be displayed

    Examples:
      | username            | password     | expectedError                         |
      | locked_out_user     | secret_sauce | Sorry, this user has been locked out  |
      | standard_user       | wrong_pass   | Username and password do not match    |
      |                     | secret_sauce | Username is required                  |
      | standard_user       |              | Password is required                  |

  # ---------------------------------------------------------------------------
  # Session / Logout Tests
  # ---------------------------------------------------------------------------

  @Login @Logout @Smoke
  Scenario: User can successfully log out
    When the user enters valid credentials
    Then the user should be redirected to the inventory page
    When the user logs out
    Then the login page should be displayed again
