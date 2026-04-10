package com.framework.steps;

import com.framework.pages.CartPage;
import com.framework.pages.CheckoutPage;
import com.framework.pages.DashboardPage;
import com.framework.utils.ExcelUtils;
import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.assertj.core.api.Assertions;

import java.util.List;
import java.util.Map;

/**
 * CartSteps — Step Definitions for Cart.feature and Checkout.feature
 */
public class CartSteps {

    private static final Logger log = LogManager.getLogger(CartSteps.class);

    private CartPage cartPage;
    private CheckoutPage checkoutPage;
    private DashboardPage dashboardPage;

    // ── Given Steps ───────────────────────────────────────────────────────────

    @Given("the user has {string} in the cart")
    public void theUserHasProductInCart(String productName) {
        dashboardPage = new DashboardPage();
        dashboardPage.addProductToCart(productName);
        cartPage = dashboardPage.goToCart();
        Assertions.assertThat(cartPage.isProductInCart(productName))
            .as("Product '%s' should be in cart", productName)
            .isTrue();
    }

    @Given("the user is on the cart page")
    public void theUserIsOnCartPage() {
        dashboardPage = new DashboardPage();
        cartPage = dashboardPage.goToCart();
        Assertions.assertThat(cartPage.isCartPageLoaded())
            .as("Cart page should be loaded")
            .isTrue();
    }

    @Given("the user has {int} item(s) in the cart")
    public void theUserHasNItemsInCart(int count) {
        dashboardPage = new DashboardPage();
        List<String> products = dashboardPage.getAllProductNames();
        for (int i = 0; i < Math.min(count, products.size()); i++) {
            dashboardPage.addProductToCart(products.get(i));
        }
        cartPage = dashboardPage.goToCart();
        Assertions.assertThat(cartPage.getCartItemCount())
            .as("Cart should have %d item(s)", count)
            .isEqualTo(count);
    }

    // ── When Steps ────────────────────────────────────────────────────────────

    @When("the user removes {string} from the cart")
    public void theUserRemovesFromCart(String productName) {
        log.info("STEP: Removing '{}' from cart", productName);
        cartPage.removeItem(productName);
    }

    @When("the user clicks Continue Shopping")
    public void theUserClicksContinueShopping() {
        dashboardPage = cartPage.continueShopping();
    }

    @When("the user proceeds to checkout")
    public void theUserProceedsToCheckout() {
        log.info("STEP: Proceeding to checkout");
        checkoutPage = cartPage.proceedToCheckout();
    }

    @When("the user fills in checkout information with first name {string}, last name {string}, and zip {string}")
    public void theUserFillsCheckoutInfo(String firstName, String lastName, String zip) {
        log.info("STEP: Filling checkout info for {} {}", firstName, lastName);
        checkoutPage.fillShippingInfo(firstName, lastName, zip);
    }

    @When("the user fills checkout info from Excel row {int}")
    public void theUserFillsCheckoutInfoFromExcel(int rowIndex) {
        log.info("STEP: Filling checkout info from Excel row {}", rowIndex);
        Map<String, String> data = ExcelUtils.getRow("CheckoutData", rowIndex);
        checkoutPage.fillShippingInfo(
            data.get("firstName"),
            data.get("lastName"),
            data.get("postalCode")
        );
    }

    @When("the user clicks the Continue button on checkout")
    public void theUserClicksContinueOnCheckout() {
        checkoutPage.clickContinue();
    }

    @When("the user clicks Finish")
    public void theUserClicksFinish() {
        log.info("STEP: Placing the order");
        checkoutPage.clickFinish();
    }

    @When("the user submits checkout with empty information")
    public void theUserSubmitsEmptyCheckout() {
        checkoutPage.clickContinue();
    }

    // ── Then Steps ────────────────────────────────────────────────────────────

    @Then("the cart should contain {int} item(s)")
    public void theCartShouldContainNItems(int expected) {
        int actual = cartPage.getCartItemCount();
        Assertions.assertThat(actual)
            .as("Cart should contain %d item(s)", expected)
            .isEqualTo(expected);
    }

    @Then("the cart should be empty")
    public void theCartShouldBeEmpty() {
        Assertions.assertThat(cartPage.isCartEmpty())
            .as("Cart should be empty after removing all items")
            .isTrue();
    }

    @Then("{string} should be in the cart")
    public void productShouldBeInCart(String productName) {
        Assertions.assertThat(cartPage.isProductInCart(productName))
            .as("Product '%s' should be present in cart", productName)
            .isTrue();
    }

    @Then("{string} should NOT be in the cart")
    public void productShouldNotBeInCart(String productName) {
        Assertions.assertThat(cartPage.isProductInCart(productName))
            .as("Product '%s' should have been removed from cart", productName)
            .isFalse();
    }

    @Then("the order confirmation page should be displayed")
    public void orderConfirmationShouldBeDisplayed() {
        Assertions.assertThat(checkoutPage.isOrderConfirmed())
            .as("Order confirmation page should be displayed")
            .isTrue();
    }

    @Then("the confirmation header should say {string}")
    public void confirmationHeaderShouldSay(String expectedHeader) {
        Assertions.assertThat(checkoutPage.getConfirmationHeader())
            .as("Confirmation header text should match")
            .isEqualToIgnoringCase(expectedHeader);
    }

    @Then("a checkout error {string} should be shown")
    public void checkoutErrorShouldBeShown(String expectedError) {
        Assertions.assertThat(checkoutPage.isCheckoutErrorDisplayed())
            .as("Checkout error should be displayed")
            .isTrue();
        Assertions.assertThat(checkoutPage.getCheckoutError())
            .as("Checkout error text should match")
            .containsIgnoringCase(expectedError);
    }

    @Then("the checkout summary should show {int} item(s)")
    public void checkoutSummaryShouldShowItems(int expectedCount) {
        Assertions.assertThat(checkoutPage.getOrderItemCount())
            .as("Checkout summary should show %d item(s)", expectedCount)
            .isEqualTo(expectedCount);
    }

    @Then("the total price should not be empty")
    public void totalPriceShouldNotBeEmpty() {
        Assertions.assertThat(checkoutPage.getTotal())
            .as("Total price should be visible and non-empty")
            .isNotEmpty()
            .startsWith("Total:");
    }
}
