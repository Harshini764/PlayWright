package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.ProductsPage;

/**
 * Automated UI tests for SauceDemo authentication scenarios.
 */
public class LoginTest extends BaseTest {

    @Test
    public void validLogin() {
        LoginPage loginPage = new LoginPage(page);
        ProductsPage productsPage = new ProductsPage(page);

        loginPage.openLoginPage();
        loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(productsPage.isOnProductsPage(), "Expected user to land on inventory page");
        Assert.assertEquals(productsPage.getPageTitle(), "Products");
        logger.info("Valid login successful");
    }

    @Test
    public void invalidLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("wrong_user", "wrong_password");

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner for invalid credentials");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username and password do not match"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Invalid login test passed");
    }

    @Test
    public void lockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.login("locked_out_user", "secret_sauce");

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner for locked out user");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Sorry, this user has been locked out"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Locked out user login test passed");
    }

    @Test
    public void emptyCredentialsLogin() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.openLoginPage();
        loginPage.clickLogin();

        Assert.assertTrue(loginPage.isErrorVisible(), "Expected error banner when submitting empty credentials");
        Assert.assertTrue(
                loginPage.getErrorMessage().contains("Username is required"),
                "Unexpected error message: " + loginPage.getErrorMessage());
        logger.info("Empty credentials login test passed");
    }
}
