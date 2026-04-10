# =============================================================================
# Feature  : Shopping Cart and Checkout
# App      : SauceDemo (https://www.saucedemo.com/cart.html)
# Coverage : Cart operations, checkout flow, order confirmation, validations
# Tags     : @Cart, @Checkout, @Regression, @E2E
# =============================================================================

@Cart @Regression
Feature: Shopping Cart and Checkout Process

  As a logged-in SauceDemo user
  I want to manage my shopping cart and complete checkout
  So that I can successfully purchase products

  Background:
    Given the user is already logged in as "valid"

  # ---------------------------------------------------------------------------
  # Cart Operations
  # ---------------------------------------------------------------------------

  @Cart @Smoke
  Scenario: View an empty cart
    When the user navigates to the cart
    Then the cart should be empty

  @Cart @Smoke
  Scenario: View cart with one item
    Given the user has "Sauce Labs Backpack" in the cart
    Then the cart should contain 1 item(s)
    And "Sauce Labs Backpack" should be in the cart

  @Cart
  Scenario: Add and verify multiple items in cart
    Given the user is on the products page
    When the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the user navigates to the cart
    Then the cart should contain 2 item(s)
    And "Sauce Labs Backpack" should be in the cart
    And "Sauce Labs Bike Light" should be in the cart

  @Cart
  Scenario: Remove an item from the cart
    Given the user has "Sauce Labs Backpack" in the cart
    When the user removes "Sauce Labs Backpack" from the cart
    Then the cart should be empty
    And "Sauce Labs Backpack" should NOT be in the cart

  @Cart
  Scenario: Continue shopping from cart page
    Given the user has "Sauce Labs Backpack" in the cart
    When the user clicks Continue Shopping
    Then the products page should display 6 products

  # ---------------------------------------------------------------------------
  # End-to-End Checkout Flow
  # ---------------------------------------------------------------------------

  @Checkout @Smoke @E2E
  Scenario: Complete a successful checkout with one item
    Given the user has "Sauce Labs Backpack" in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user fills in checkout information with first name "John", last name "Doe", and zip "12345"
    And the user clicks the Continue button on checkout
    Then the checkout summary should show 1 item(s)
    And the total price should not be empty
    When the user clicks Finish
    Then the order confirmation page should be displayed
    And the confirmation header should say "Thank you for your order!"

  @Checkout @E2E
  Scenario: Complete checkout with multiple items using Excel data
    Given the user has 2 item(s) in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user fills checkout info from Excel row 0
    And the user clicks the Continue button on checkout
    And the user clicks Finish
    Then the order confirmation page should be displayed

  # ---------------------------------------------------------------------------
  # Checkout Validation / Negative Tests
  # ---------------------------------------------------------------------------

  @Checkout @Negative
  Scenario: Checkout fails when first name is missing
    Given the user has "Sauce Labs Backpack" in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user submits checkout with empty information
    Then a checkout error "First Name is required" should be shown

  @Checkout @Negative
  Scenario: Checkout fails when last name is missing
    Given the user has "Sauce Labs Backpack" in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user fills in checkout information with first name "John", last name "", and zip "12345"
    And the user clicks the Continue button on checkout
    Then a checkout error "Last Name is required" should be shown

  @Checkout @Negative
  Scenario: Checkout fails when postal code is missing
    Given the user has "Sauce Labs Backpack" in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user fills in checkout information with first name "Jane", last name "Smith", and zip ""
    And the user clicks the Continue button on checkout
    Then a checkout error "Postal Code is required" should be shown

  # ---------------------------------------------------------------------------
  # Scenario Outline — Checkout with different user data sets
  # ---------------------------------------------------------------------------

  @Checkout @Outline @E2E
  Scenario Outline: Complete checkout with various user data
    Given the user has "Sauce Labs Bolt T-Shirt" in the cart
    And the user is on the cart page
    When the user proceeds to checkout
    And the user fills in checkout information with first name "<firstName>", last name "<lastName>", and zip "<zip>"
    And the user clicks the Continue button on checkout
    And the user clicks Finish
    Then the order confirmation page should be displayed
    And the confirmation header should say "Thank you for your order!"

    Examples:
      | firstName | lastName  | zip    |
      | Alice     | Johnson   | 560001 |
      | Bob       | Williams  | 110011 |
      | Carol     | Martinez  | 400001 |

  # ---------------------------------------------------------------------------
  # @Ignore — Placeholder for WIP test
  # ---------------------------------------------------------------------------

  @Ignore
  Scenario: Apply promo code during checkout (Not yet implemented)
    Given the user has "Sauce Labs Backpack" in the cart
    When the user applies a promo code "SAVE10"
    Then the discount should be applied to the total
