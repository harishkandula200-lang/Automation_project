package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * CheckoutPage — SauceDemo Checkout Step One & Two Page Object
 * URL: /checkout-step-one.html  →  /checkout-step-two.html  →  /checkout-complete.html
 *
 * Handles both checkout info form and order summary in one page class.
 * Demonstrates: CSS attribute selectors, XPath with position(), ID-based locators.
 */
public class CheckoutPage extends BasePage {

    // ── Step One: Customer Info ───────────────────────────────────────────────

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(css = "[data-test='continue']")
    private WebElement continueButton;

    @FindBy(css = "[data-test='cancel']")
    private WebElement cancelButton;

    @FindBy(xpath = "//h3[@data-test='error']")
    private WebElement checkoutErrorMessage;

    // ── Step Two: Order Summary ───────────────────────────────────────────────

    @FindBy(css = "[data-test='finish']")
    private WebElement finishButton;

    @FindBy(xpath = "//div[@class='summary_subtotal_label']")
    private WebElement subtotalLabel;

    @FindBy(xpath = "//div[@class='summary_tax_label']")
    private WebElement taxLabel;

    @FindBy(xpath = "//div[contains(@class,'summary_total_label')]")
    private WebElement totalLabel;

    @FindBy(css = ".cart_item")
    private java.util.List<WebElement> orderItems;

    // ── Confirmation Page ─────────────────────────────────────────────────────

    @FindBy(css = "[data-test='complete-header']")
    private WebElement confirmationHeader;

    @FindBy(css = "[data-test='complete-text']")
    private WebElement confirmationText;

    @FindBy(css = "[data-test='back-to-products']")
    private WebElement backToProductsButton;

    @FindBy(xpath = "//img[@class='pony_express']")
    private WebElement confirmationImage;

    // ── Step One Actions ──────────────────────────────────────────────────────

    public CheckoutPage enterFirstName(String firstName) {
        log.debug("Entering first name: {}", firstName);
        type(firstNameField, firstName);
        return this;
    }

    public CheckoutPage enterLastName(String lastName) {
        log.debug("Entering last name: {}", lastName);
        type(lastNameField, lastName);
        return this;
    }

    public CheckoutPage enterPostalCode(String postalCode) {
        log.debug("Entering postal code: {}", postalCode);
        type(postalCodeField, postalCode);
        return this;
    }

    public CheckoutPage fillShippingInfo(String firstName, String lastName, String postalCode) {
        log.info("Filling shipping info: {} {} - {}", firstName, lastName, postalCode);
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        return this;
    }

    public CheckoutPage clickContinue() {
        log.info("Clicking Continue on checkout step one");
        click(continueButton);
        return this;
    }

    public CartPage clickCancel() {
        log.info("Cancelling checkout");
        click(cancelButton);
        return new CartPage();
    }

    public boolean isCheckoutErrorDisplayed() {
        return isDisplayed(checkoutErrorMessage);
    }

    public String getCheckoutError() {
        return getText(checkoutErrorMessage);
    }

    // ── Step Two Actions ──────────────────────────────────────────────────────

    public int getOrderItemCount() {
        return orderItems.size();
    }

    public String getSubtotal() {
        return getText(subtotalLabel);
    }

    public String getTax() {
        return getText(taxLabel);
    }

    public String getTotal() {
        return getText(totalLabel);
    }

    public CheckoutPage clickFinish() {
        log.info("Clicking Finish — placing order");
        click(finishButton);
        return this;
    }

    // ── Confirmation Page ─────────────────────────────────────────────────────

    public boolean isOrderConfirmed() {
        boolean confirmed = isDisplayed(confirmationHeader);
        log.info("Order confirmation displayed: {}", confirmed);
        return confirmed;
    }

    public String getConfirmationHeader() {
        return getText(confirmationHeader);
    }

    public String getConfirmationText() {
        return getText(confirmationText);
    }

    public DashboardPage backToProducts() {
        log.info("Going back to products after order");
        click(backToProductsButton);
        return new DashboardPage();
    }

    // ── Combined Flow ─────────────────────────────────────────────────────────

    /**
     * Complete the entire checkout flow in one call.
     */
    public CheckoutPage completeCheckout(String firstName, String lastName, String postalCode) {
        fillShippingInfo(firstName, lastName, postalCode);
        clickContinue();
        clickFinish();
        return this;
    }
}
