package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductsPage;

import java.util.List;

/**
 * Automated UI tests for SauceDemo shopping cart workflows.
 */
public class CartTest extends BaseTest {

    @Test
    public void addProductToCart() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        productsPage.addBackpackToCart();
        Assert.assertEquals(productsPage.getCartBadgeCount(), 1);
        productsPage.openCart();

        Assert.assertEquals(cartPage.getProductName(), "Sauce Labs Backpack");
        logger.info("Product successfully added to cart");
    }

    @Test
    public void addMultipleProductsToCart() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        productsPage.addProductToCart("Sauce Labs Backpack");
        productsPage.addProductToCart("Sauce Labs Bike Light");
        Assert.assertEquals(productsPage.getCartBadgeCount(), 2);

        productsPage.openCart();
        List<String> items = cartPage.getProductNames();
        Assert.assertEquals(cartPage.getCartItemCount(), 2);
        Assert.assertTrue(items.contains("Sauce Labs Backpack"));
        Assert.assertTrue(items.contains("Sauce Labs Bike Light"));
        logger.info("Multiple products verified in cart: {}", items);
    }

    @Test
    public void removeProductFromCart() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);
        CartPage cartPage = new CartPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        productsPage.addProductToCart("Sauce Labs Backpack");
        productsPage.openCart();
        Assert.assertTrue(cartPage.isProductInCart("Sauce Labs Backpack"));

        cartPage.removeProduct("Sauce Labs Backpack");
        Assert.assertEquals(cartPage.getCartItemCount(), 0);
        logger.info("Product successfully removed from cart");
    }
}
