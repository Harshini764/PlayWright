package base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import config.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Base test fixture managing Playwright, Browser, BrowserContext, and Page lifecycle.
 */
public class BaseTest {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeClass(alwaysRun = true)
    public void setupBrowser() {
        String browserName = ConfigReader.getBrowser();
        boolean headless = ConfigReader.isHeadless();
        double slowMo = ConfigReader.getSlowMo();

        logger.info("Launching Playwright browser={} (headless={}, slowMo={}ms)", browserName, headless, slowMo);
        playwright = Playwright.create();

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(slowMo);

        browser = switch (browserName) {
            case "firefox" -> playwright.firefox().launch(options);
            case "webkit" -> playwright.webkit().launch(options);
            case "chromium" -> playwright.chromium().launch(options);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browserName + "'. Expected: chromium, firefox, or webkit.");
        };
    }

    @BeforeMethod(alwaysRun = true)
    public void setupPage() {
        context = browser.newContext();
        page = context.newPage();
        page.setDefaultTimeout(ConfigReader.getTimeoutMs());
    }

    @AfterMethod(alwaysRun = true)
    public void closePage(ITestResult result) {
        try {
            if (result != null && result.getStatus() == ITestResult.FAILURE
                    && page != null && ConfigReader.isScreenshotOnFailure()) {
                captureFailureScreenshot(result.getMethod().getMethodName());
            }
        } finally {
            if (context != null) {
                context.close();
                context = null;
                page = null;
            }
        }
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        try {
            if (browser != null) {
                browser.close();
                browser = null;
            }
        } finally {
            if (playwright != null) {
                playwright.close();
                playwright = null;
            }
        }
    }

    private void captureFailureScreenshot(String testName) {
        try {
            Path screenshotsDir = Paths.get("target", "screenshots");
            Files.createDirectories(screenshotsDir);
            Path destination = screenshotsDir.resolve(testName + ".png");
            page.screenshot(new Page.ScreenshotOptions().setPath(destination).setFullPage(true));
            logger.info("Saved failure screenshot to {}", destination.toAbsolutePath());
        } catch (Exception e) {
            logger.warn("Failed to capture failure screenshot for {}: {}", testName, e.getMessage());
        }
    }
}
