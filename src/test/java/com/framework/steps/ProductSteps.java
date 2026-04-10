package com.framework.steps;

import com.framework.pages.CartPage;
import com.framework.pages.DashboardPage;
import com.framework.pages.ProductDetailsPage;
import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.Assertions;

import java.util.List;

/**
 * ProductSteps — Step Definitions for Products.feature
 *
 * Covers:
 *  - Product listing assertions
 *  - Adding/removing products from cart
 *  - Product sorting
 *  - Product detail page navigation
 *  - Cart badge count verification
 */
public class ProductSteps {

    private static final Logger log = LogManager.getLogger(ProductSteps.class);

    private DashboardPage dashboardPage;
    private ProductDetailsPage productDetailsPage;
    private CartPage cartPage;

    // Shared state set by LoginSteps (same Cucumber scenario, same glue class scope)
    // NOTE: Cucumber PicoContainer DI would be the production approach;
    // here we use the simple approach of page methods returning new page objects.

    // ── Given Steps ───────────────────────────────────────────────────────────

    @Given("the user is on the products page")
    public void theUserIsOnProductsPage() {
        dashboardPage = new DashboardPage();
        Assertions.assertThat(dashboardPage.isDashboardLoaded())
            .as("Products page should be loaded")
            .isTrue();
    }

    // ── When Steps ────────────────────────────────────────────────────────────

    @When("the user adds {string} to the cart")
    public void theUserAddsProductToCart(String productName) {
        log.info("STEP: Adding '{}' to cart", productName);
        dashboardPage = new DashboardPage();
        dashboardPage.addProductToCart(productName);
    }

    @When("the user adds the following products to the cart:")
    public void theUserAddsMultipleProductsToCart(List<String> products) {
        log.info("STEP: Adding {} products to cart", products.size());
        dashboardPage = new DashboardPage();
        for (String product : products) {
            dashboardPage.addProductToCart(product);
            log.debug("Added: '{}'", product);
        }
    }

    @When("the user removes {string} from the cart on the dashboard")
    public void theUserRemovesProductFromDashboard(String productName) {
        log.info("STEP: Removing '{}' from cart on dashboard", productName);
        dashboardPage = new DashboardPage();
        dashboardPage.removeProductFromCart(productName);
    }

    @When("the user sorts products by {string}")
    public void theUserSortsProductsBy(String sortOption) {
        log.info("STEP: Sorting products by '{}'", sortOption);
        dashboardPage = new DashboardPage();
        dashboardPage.sortBy(sortOption);
    }

    @When("the user clicks on product {string}")
    public void theUserClicksOnProduct(String productName) {
        log.info("STEP: Clicking on product '{}'", productName);
        dashboardPage = new DashboardPage();
        dashboardPage.clickOnProduct(productName);
        productDetailsPage = new ProductDetailsPage();
    }

    @When("the user adds the product from the detail page")
    public void theUserAddsFromDetailPage() {
        log.info("STEP: Adding product from detail page");
        productDetailsPage.addToCart();
    }

    @When("the user goes back to product list from detail page")
    public void theUserGoesBackToProductList() {
        dashboardPage = productDetailsPage.goBackToProducts();
    }

    @When("the user navigates to the cart")
    public void theUserNavigatesToCart() {
        log.info("STEP: Navigating to cart");
        dashboardPage = new DashboardPage();
        cartPage = dashboardPage.goToCart();
    }

    // ── Then Steps ────────────────────────────────────────────────────────────

    @Then("the products page should display {int} products")
    public void theProductsPageShouldDisplayNProducts(int expectedCount) {
        dashboardPage = new DashboardPage();
        int actualCount = dashboardPage.getProductCount();
        log.info("STEP: Verifying product count. Expected: {}, Actual: {}", expectedCount, actualCount);
        Assertions.assertThat(actualCount)
            .as("Products page should display exactly %d products", expectedCount)
            .isEqualTo(expectedCount);
    }

    @Then("the cart badge should show {int} item(s)")
    public void theCartBadgeShouldShowItems(int expectedCount) {
        dashboardPage = new DashboardPage();
        int actualCount = dashboardPage.getCartItemCount();
        log.info("STEP: Cart badge count. Expected: {}, Actual: {}", expectedCount, actualCount);
        Assertions.assertThat(actualCount)
            .as("Cart badge should show %d item(s)", expectedCount)
            .isEqualTo(expectedCount);
    }

    @Then("the cart badge should not be visible")
    public void theCartBadgeShouldNotBeVisible() {
        dashboardPage = new DashboardPage();
        Assertions.assertThat(dashboardPage.isCartBadgeVisible())
            .as("Cart badge should NOT be visible when cart is empty")
            .isFalse();
    }

    @Then("the product {string} should be visible in the list")
    public void theProductShouldBeVisibleInList(String productName) {
        dashboardPage = new DashboardPage();
        Assertions.assertThat(dashboardPage.isProductVisible(productName))
            .as("Product '%s' should be visible on dashboard", productName)
            .isTrue();
    }

    @Then("the product names should be sorted alphabetically A to Z")
    public void productsShouldBeSortedAtoZ() {
        dashboardPage = new DashboardPage();
        List<String> actualNames = dashboardPage.getAllProductNames();
        List<String> sortedNames = actualNames.stream().sorted().toList();
        Assertions.assertThat(actualNames)
            .as("Products should be in A-Z alphabetical order")
            .isEqualTo(sortedNames);
    }

    @Then("the product names should be sorted Z to A")
    public void productsShouldBeSortedZtoA() {
        dashboardPage = new DashboardPage();
        List<String> actualNames = dashboardPage.getAllProductNames();
        List<String> sortedDesc = actualNames.stream().sorted(java.util.Comparator.reverseOrder()).toList();
        Assertions.assertThat(actualNames)
            .as("Products should be in Z-A reverse alphabetical order")
            .isEqualTo(sortedDesc);
    }

    @Then("the product detail page should show the correct name {string}")
    public void productDetailPageShouldShowCorrectName(String expectedName) {
        Assertions.assertThat(productDetailsPage.getProductName())
            .as("Product detail page should show correct product name")
            .isEqualTo(expectedName);
    }

    @Then("the product image should be displayed on the detail page")
    public void productImageShouldBeDisplayed() {
        Assertions.assertThat(productDetailsPage.isProductImageDisplayed())
            .as("Product image should be visible on detail page")
            .isTrue();
    }

    @Then("the active sort option should be {string}")
    public void activeSortOptionShouldBe(String expected) {
        dashboardPage = new DashboardPage();
        Assertions.assertThat(dashboardPage.getActiveSortOption())
            .as("Active sort option should match")
            .isEqualTo(expected);
    }
}
