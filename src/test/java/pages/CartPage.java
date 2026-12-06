package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

/**
 * Page Object for the SauceDemo shopping cart page.
 */
public class CartPage {

    private final Page page;
    private final Locator cartItems;
    private final Locator cartItemNames;
    private final Locator continueShoppingButton;
    private final Locator checkoutButton;

    public CartPage(Page page) {
        this.page = page;
        this.cartItems = page.locator(".cart_item");
        this.cartItemNames = page.locator(".cart_item .inventory_item_name");
        this.continueShoppingButton = page.locator("#continue-shopping");
        this.checkoutButton = page.locator("#checkout");
    }

    public String getProductName() {
        return cartItemNames.first().textContent();
    }

    public List<String> getProductNames() {
        return cartItemNames.allTextContents();
    }

    public int getCartItemCount() {
        return cartItems.count();
    }

    public boolean isProductInCart(String productName) {
        return getProductNames().contains(productName);
    }

    public void removeProduct(String productName) {
        Locator cartItem = cartItems.filter(new Locator.FilterOptions().setHasText(productName));
        cartItem.locator("button:has-text('Remove')").click();
    }

    public void continueShopping() {
        continueShoppingButton.click();
        page.waitForURL("**/inventory.html");
    }

    public void clickCheckout() {
        checkoutButton.click();
        page.waitForURL("**/checkout-step-one.html");
    }
}
