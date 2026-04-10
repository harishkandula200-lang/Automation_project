package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CartPage — SauceDemo Shopping Cart Page Object
 * URL: https://www.saucedemo.com/cart.html
 */
public class CartPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────

    @FindBy(css = "[data-test='title']")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private List<WebElement> cartItems;

    @FindBy(xpath = "//div[@class='cart_item_label']//div[@data-test='inventory-item-name']")
    private List<WebElement> cartItemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> cartItemPrices;

    @FindBy(css = "[data-test='continue-shopping']")
    private WebElement continueShoppingButton;

    @FindBy(css = "[data-test='checkout']")
    private WebElement checkoutButton;

    @FindBy(xpath = "//div[contains(@class,'cart_quantity_label')]")
    private WebElement quantityLabel;

    // Dynamic locator: remove item by product name
    private static By removeButtonFor(String productName) {
        return By.xpath(String.format(
            "//div[text()='%s']/ancestor::div[@class='cart_item']//button[contains(@data-test,'remove')]",
            productName
        ));
    }

    // ── Page Validation ───────────────────────────────────────────────────────

    public boolean isCartPageLoaded() {
        boolean loaded = isDisplayed(pageTitle);
        log.info("Cart page loaded: {}", loaded);
        return loaded;
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    // ── Cart Item Queries ─────────────────────────────────────────────────────

    public int getCartItemCount() {
        return cartItems.size();
    }

    public List<String> getCartItemNames() {
        return cartItemNames.stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    public List<String> getCartItemPrices() {
        return cartItemPrices.stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    public boolean isProductInCart(String productName) {
        return getCartItemNames().stream()
            .anyMatch(name -> name.equalsIgnoreCase(productName));
    }

    public boolean isCartEmpty() {
        return cartItems.isEmpty();
    }

    // ── Cart Actions ──────────────────────────────────────────────────────────

    public CartPage removeItem(String productName) {
        log.info("Removing item from cart: '{}'", productName);
        click(removeButtonFor(productName));
        return this;
    }

    public DashboardPage continueShopping() {
        log.info("Clicking Continue Shopping");
        click(continueShoppingButton);
        return new DashboardPage();
    }

    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to Checkout");
        click(checkoutButton);
        return new CheckoutPage();
    }
}
