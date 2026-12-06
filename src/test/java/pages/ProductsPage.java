package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;

/**
 * Page Object for the SauceDemo inventory/products catalog page.
 */
public class ProductsPage {

    private final Page page;
    private final Locator pageTitle;
    private final Locator cartLink;
    private final Locator cartBadge;

    public ProductsPage(Page page) {
        this.page = page;
        this.pageTitle = page.locator("[data-test='title']");
        this.cartLink = page.locator(".shopping_cart_link");
        this.cartBadge = page.locator("[data-test='shopping-cart-badge']");
    }

    public boolean isOnProductsPage() {
        try {
            page.waitForURL("**/inventory.html", new Page.WaitForURLOptions().setTimeout(5000));
            pageTitle.waitFor(new Locator.WaitForOptions().setTimeout(5000));
            return pageTitle.isVisible();
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public String getPageTitle() {
        return pageTitle.textContent();
    }

    public void addBackpackToCart() {
        page.locator("#add-to-cart-sauce-labs-backpack").click();
    }

    public void addProductToCart(String productName) {
        Locator itemCard = page.locator(".inventory_item", new Page.LocatorOptions().setHasText(productName));
        itemCard.locator("button:has-text('Add to cart')").click();
    }

    public int getCartBadgeCount() {
        if (!cartBadge.isVisible()) {
            return 0;
        }
        return Integer.parseInt(cartBadge.textContent().trim());
    }

    public void openCart() {
        cartLink.click();
        page.waitForURL("**/cart.html");
    }
}
