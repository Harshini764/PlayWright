package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import config.ConfigReader;

/**
 * Page Object for the SauceDemo login page.
 */
public class LoginPage {

    private final Page page;
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorBanner;

    public LoginPage(Page page) {
        this.page = page;
        this.usernameInput = page.locator("#user-name");
        this.passwordInput = page.locator("#password");
        this.loginButton = page.locator("#login-button");
        this.errorBanner = page.locator("[data-test='error']");
    }

    public void openLoginPage() {
        page.navigate(ConfigReader.getBaseUrl());
    }

    public void enterUsername(String username) {
        usernameInput.fill(username);
    }

    public void enterPassword(String password) {
        passwordInput.fill(password);
    }

    public void clickLogin() {
        loginButton.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isErrorVisible() {
        try {
            errorBanner.waitFor(new Locator.WaitForOptions().setTimeout(5000));
            return errorBanner.isVisible();
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return errorBanner.textContent();
    }

    public boolean isOnLoginPage() {
        return loginButton.isVisible();
    }
}
