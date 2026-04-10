# =============================================================================
# Feature  : Product Catalog
# App      : SauceDemo (https://www.saucedemo.com/inventory.html)
# Coverage : Product listing, sorting, add/remove from cart, product details
# Tags     : @Products, @Regression, @Smoke
# =============================================================================

@Products @Regression
Feature: Product Catalog and Inventory Management

  As a logged-in SauceDemo user
  I want to browse and manage products in the inventory
  So that I can add desired items to my shopping cart

  Background:
    Given the user is already logged in as "valid"
    And the user is on the products page

  # ---------------------------------------------------------------------------
  # Product Listing Verification
  # ---------------------------------------------------------------------------

  @Products @Smoke
  Scenario: Verify the inventory page displays all products
    Then the products page should display 6 products

  @Products @Smoke
  Scenario: Verify all products are visible by default
    Then the product "Sauce Labs Backpack" should be visible in the list
    And the product "Sauce Labs Bike Light" should be visible in the list
    And the product "Sauce Labs Bolt T-Shirt" should be visible in the list

  # ---------------------------------------------------------------------------
  # Add to Cart
  # ---------------------------------------------------------------------------

  @Products @Cart @Smoke
  Scenario: Add a single product to the cart
    When the user adds "Sauce Labs Backpack" to the cart
    Then the cart badge should show 1 item(s)

  @Products @Cart
  Scenario: Add multiple products to the cart
    When the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    Then the cart badge should show 2 item(s)

  @Products @Cart
  Scenario: Add all products to the cart
    When the user adds "Sauce Labs Backpack" to the cart
    And the user adds "Sauce Labs Bike Light" to the cart
    And the user adds "Sauce Labs Bolt T-Shirt" to the cart
    Then the cart badge should show 3 item(s)

  # ---------------------------------------------------------------------------
  # Remove from Cart (from dashboard)
  # ---------------------------------------------------------------------------

  @Products @Cart
  Scenario: Remove a product from the cart on the dashboard
    When the user adds "Sauce Labs Backpack" to the cart
    And the cart badge should show 1 item(s)
    And the user removes "Sauce Labs Backpack" from the cart on the dashboard
    Then the cart badge should not be visible

  # ---------------------------------------------------------------------------
  # Product Sorting
  # ---------------------------------------------------------------------------

  @Products @Sort
  Scenario: Sort products by Name A to Z
    When the user sorts products by "Name (A to Z)"
    Then the product names should be sorted alphabetically A to Z
    And the active sort option should be "Name (A to Z)"

  @Products @Sort
  Scenario: Sort products by Name Z to A
    When the user sorts products by "Name (Z to A)"
    Then the product names should be sorted Z to A

  @Products @Sort
  Scenario: Sort products by Price Low to High
    When the user sorts products by "Price (low to high)"
    Then the active sort option should be "Price (low to high)"

  @Products @Sort
  Scenario: Sort products by Price High to Low
    When the user sorts products by "Price (high to low)"
    Then the active sort option should be "Price (high to low)"

  # ---------------------------------------------------------------------------
  # Product Detail Page
  # ---------------------------------------------------------------------------

  @Products @Detail
  Scenario: View product detail page
    When the user clicks on product "Sauce Labs Backpack"
    Then the product detail page should show the correct name "Sauce Labs Backpack"
    And the product image should be displayed on the detail page

  @Products @Detail @Cart
  Scenario: Add product to cart from detail page
    When the user clicks on product "Sauce Labs Fleece Jacket"
    And the user adds the product from the detail page
    And the user goes back to product list from detail page
    Then the cart badge should show 1 item(s)

  # ---------------------------------------------------------------------------
  # Scenario Outline — Multi-product verification
  # ---------------------------------------------------------------------------

  @Products @Outline
  Scenario Outline: Verify individual products are visible in the inventory
    Then the product "<productName>" should be visible in the list

    Examples:
      | productName                   |
      | Sauce Labs Backpack           |
      | Sauce Labs Bike Light         |
      | Sauce Labs Bolt T-Shirt       |
      | Sauce Labs Fleece Jacket      |
      | Sauce Labs Onesie             |
      | Test.allTheThings() T-Shirt (Red) |
