package com.framework.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * ProductDetailsPage — Single Product Detail View
 * URL: https://www.saucedemo.com/inventory-item.html?id=X
 */
public class ProductDetailsPage extends BasePage {

    @FindBy(css = "[data-test='inventory-item-name']")
    private WebElement productName;

    @FindBy(css = "[data-test='inventory-item-desc']")
    private WebElement productDescription;

    @FindBy(css = "[data-test='inventory-item-price']")
    private WebElement productPrice;

    @FindBy(css = "button[data-test*='add-to-cart']")
    private WebElement addToCartButton;

    @FindBy(css = "button[data-test*='remove']")
    private WebElement removeButton;

    @FindBy(css = "[data-test='back-to-products']")
    private WebElement backToProductsLink;

    @FindBy(xpath = "//img[@class='inventory_details_img']")
    private WebElement productImage;

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public String getProductPrice() {
        return getText(productPrice);
    }

    public boolean isProductImageDisplayed() {
        return isDisplayed(productImage);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    public ProductDetailsPage addToCart() {
        log.info("Adding product to cart from details page");
        click(addToCartButton);
        return this;
    }

    public ProductDetailsPage removeFromCart() {
        log.info("Removing product from cart on details page");
        click(removeButton);
        return this;
    }

    public DashboardPage goBackToProducts() {
        log.info("Navigating back to products list");
        click(backToProductsLink);
        return new DashboardPage();
    }

    public boolean isAddToCartButtonVisible() {
        return isDisplayed(addToCartButton);
    }

    public boolean isRemoveButtonVisible() {
        return isDisplayed(removeButton);
    }
}
