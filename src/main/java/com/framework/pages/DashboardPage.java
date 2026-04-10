package com.framework.pages;

import com.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DashboardPage — SauceDemo Products/Inventory Page Object
 *
 * URL: https://www.saucedemo.com/inventory.html
 *
 * This page represents the main product listing after login.
 * Demonstrates:
 *  - @FindAll for multiple matching elements
 *  - CSS attribute selectors
 *  - XPath with predicates
 *  - Dynamic locator building (By.xpath with String.format)
 */
public class DashboardPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────

    /** CSS — page title */
    @FindBy(css = ".title")
    private WebElement pageTitle;

    /** CSS data-test attribute selector */
    @FindBy(css = "[data-test='inventory-container']")
    private WebElement inventoryContainer;

    /** XPath — all product names */
    @FindBy(xpath = "//div[@data-test='inventory-item-name']")
    private List<WebElement> productNames;

    /** CSS — all product prices */
    @FindBy(css = ".inventory_item_price")
    private List<WebElement> productPrices;

    /** @FindAll — targets multiple CSS selectors for product cards */
    @FindAll({
        @FindBy(css = ".inventory_item"),
        @FindBy(xpath = "//div[@class='inventory_item']")
    })
    private List<WebElement> productCards;

    /** CSS — shopping cart badge (shows item count) */
    @FindBy(css = "[data-test='shopping-cart-badge']")
    private WebElement cartBadge;

    /** CSS — shopping cart link */
    @FindBy(css = "[data-test='shopping-cart-link']")
    private WebElement cartLink;

    /** CSS — sort dropdown */
    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sortDropdown;

    /** XPath — hamburger menu button */
    @FindBy(xpath = "//button[@id='react-burger-menu-btn']")
    private WebElement menuButton;

    /** CSS — logout link in menu */
    @FindBy(css = "#logout_sidebar_link")
    private WebElement logoutLink;

    /** By.linkText — about link */
    public static final By ABOUT_LINK_LOCATOR = By.linkText("About");

    // ── Dynamic Locators (built at runtime) ───────────────────────────────────

    /** XPath to find "Add to Cart" button for a specific product by name */
    private static By addToCartButtonFor(String productName) {
        return By.xpath(String.format(
            "//div[text()='%s']/ancestor::div[@class='inventory_item']" +
            "//button[contains(@data-test,'add-to-cart')]",
            productName
        ));
    }

    /** CSS to find "Remove" button for a specific product by its data attribute */
    private static By removeButtonFor(String productName) {
        return By.xpath(String.format(
            "//div[text()='%s']/ancestor::div[@class='inventory_item']" +
            "//button[contains(@data-test,'remove')]",
            productName
        ));
    }

    /** Product detail link by name */
    private static By productLinkFor(String productName) {
        return By.xpath(String.format(
            "//div[@data-test='inventory-item-name'][text()='%s']", productName
        ));
    }

    // ── Page Validation ───────────────────────────────────────────────────────

    public boolean isDashboardLoaded() {
        boolean loaded = isDisplayed(inventoryContainer);
        log.info("Dashboard loaded: {}", loaded);
        return loaded;
    }

    public String getDashboardTitle() {
        return getText(pageTitle);
    }

    // ── Product Interactions ──────────────────────────────────────────────────

    public List<String> getAllProductNames() {
        return productNames.stream()
            .map(el -> el.getText().trim())
            .collect(Collectors.toList());
    }

    public List<String> getAllProductPrices() {
        return productPrices.stream()
            .map(el -> el.getText().trim())
            .collect(Collectors.toList());
    }

    public int getProductCount() {
        return productCards.size();
    }

    public DashboardPage addProductToCart(String productName) {
        log.info("Adding product to cart: '{}'", productName);
        click(addToCartButtonFor(productName));
        return this;
    }

    public DashboardPage removeProductFromCart(String productName) {
        log.info("Removing product from cart: '{}'", productName);
        click(removeButtonFor(productName));
        return this;
    }

    public DashboardPage clickOnProduct(String productName) {
        log.info("Clicking on product: '{}'", productName);
        click(productLinkFor(productName));
        return this;
    }

    public boolean isProductVisible(String productName) {
        return !findElements(productLinkFor(productName)).isEmpty();
    }

    // ── Sorting ───────────────────────────────────────────────────────────────

    public DashboardPage sortBy(String sortOption) {
        log.info("Sorting products by: '{}'", sortOption);
        selectByVisibleText(sortDropdown, sortOption);
        return this;
    }

    public String getActiveSortOption() {
        return getSelectedOption(sortDropdown);
    }

    // ── Cart ──────────────────────────────────────────────────────────────────

    public int getCartItemCount() {
        try {
            return Integer.parseInt(getText(cartBadge));
        } catch (Exception e) {
            return 0; // Badge not shown when cart is empty
        }
    }

    public boolean isCartBadgeVisible() {
        return isDisplayed(cartBadge);
    }

    public CartPage goToCart() {
        log.info("Navigating to Cart");
        click(cartLink);
        return new CartPage();
    }

    // ── Navigation / Menu ─────────────────────────────────────────────────────

    public LoginPage logout() {
        log.info("Logging out via hamburger menu");
        click(menuButton);
        // Wait for menu animation
        WaitUtils.waitForClickability(logoutLink);
        click(logoutLink);
        return new LoginPage();
    }
}
