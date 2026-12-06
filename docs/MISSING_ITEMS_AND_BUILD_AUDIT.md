# Missing Items & Build Audit

This document lists every missing item discovered in the initial `PlayWright` repository and local build environment, the baseline test failure observed when executing the original scripts, and the additions/fixes applied to make the build reproducible.

---

## 1. Missing Items Found in the Initial Repository

### A. Build Tooling & Project Root Files
1. **No Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`)**
   - *Impact:* Running `mvn test` failed on machines without a globally installed Maven binary on `PATH`.
   - *Fix Added:* Added Apache Maven Wrapper pinned to Maven `3.9.9` (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.jar`, `.mvn/wrapper/maven-wrapper.properties`).
2. **No `.gitignore`**
   - *Impact:* Build artifacts (`target/` containing `.class` files and machine-specific Surefire reports referencing `E:\PlayWright` and `C:\Users\Admin`) were committed in Git, and local runs left untracked `test-output/` and `.vscode/` directories.
   - *Fix Added:* Added `.gitignore` covering `target/`, `test-output/`, `screenshots/`, `traces/`, IDE files (`.idea/`, `.vscode/`, `*.iml`, `.classpath`, `.project`, `.settings/`), and OS/log files, and untracked `target/` from the Git index (`git rm -r --cached target`).
3. **No `testng.xml` Suite File**
   - *Impact:* TestNG suite configuration was missing, and `maven-surefire-plugin` had no `<configuration>` block to point to a suite file or pass runtime properties.
   - *Fix Added:* Added `testng.xml` at the repository root and configured `maven-surefire-plugin` in `pom.xml` with `<suiteXmlFiles>` and `<systemPropertyVariables>`.
4. **No SLF4J Logger Binding in `pom.xml`**
   - *Impact:* Running tests emitted `SLF4J(W): No SLF4J providers were found. Defaulting to no-operation (NOP) logger implementation`.
   - *Fix Added:* Added `org.slf4j:slf4j-simple:2.0.16` (`test` scope) to `pom.xml` plus `src/test/resources/simplelogger.properties`.
5. **No Playwright CLI Execution Plugin (`exec-maven-plugin`)**
   - *Impact:* Installing Playwright browsers (`install chromium`) or launching `codegen` / `show-trace` had no Maven command configured.
   - *Fix Added:* Configured `org.codehaus.mojo:exec-maven-plugin:3.5.0` in `pom.xml` defaulting to `com.microsoft.playwright.CLI`.
6. **No Documentation (`README.md` or `docs/`)**
   - *Impact:* No instructions for prerequisites, browser installation, running tests, configuring headless/browser options, or learning the framework.
   - *Fix Added:* Created `README.md`, `docs/LEARNING_GUIDE.md`, and `docs/MISSING_ITEMS_AND_BUILD_AUDIT.md`.
7. **No CI Workflow**
   - *Impact:* No automated build/test pipeline on push or pull request.
   - *Fix Added:* Added `.github/workflows/ci.yml` for GitHub Actions (JDK 17, Chromium install, headless Maven test run, report/screenshot upload).

### B. Configuration, Fixture & Test Framework Gaps
8. **No `src/test/resources/` or Configuration Management**
   - *Impact:* `BaseTest.java` hardcoded `setHeadless(false)` and `chromium()`, and `LoginPage.java` hardcoded `"https://www.saucedemo.com/"`. CI environments without a display server or cross-browser runs were not supported without editing code.
   - *Fix Added:* Added `src/test/resources/config.properties` and `src/test/java/config/ConfigReader.java` supporting `-Dheadless`, `-Dbrowser`, `-DslowMo`, `-DtimeoutMs`, `-DbaseUrl`, and `-DscreenshotOnFailure`.
9. **Unsafe Teardown & No Failure Diagnostics in `BaseTest.java`**
   - *Impact:* `closePage()` and `closeBrowser()` lacked null checks (throwing `NullPointerException` if setup failed) and captured no screenshots on test failures.
   - *Fix Added:* Added null-safe `try/finally` teardown, `alwaysRun = true` on TestNG lifecycle annotations, SLF4J logging, and automatic full-page PNG screenshots saved to `target/screenshots/` on failure.
10. **Race Condition & Weak Locator in `ProductsPage.java` / `CartPage.java` (Baseline Failure!)**
    - *Observed Baseline Error:* Running the original `CartTest.addProductToCart` failed with:
      `PlaywrightException: Error: strict mode violation: locator(".inventory_item_name") resolved to 6 elements`
      because `ProductsPage.openCart()` clicked `.shopping_cart_link` without waiting for `**/cart.html`, and `CartPage.getProductName()` used the un-scoped `.inventory_item_name` selector (which also matches all 6 items on `inventory.html`).
    - *Fix Added:* `ProductsPage.openCart()` now waits for `page.waitForURL("**/cart.html")`, and `CartPage` scopes locators to `.cart_item .inventory_item_name`.
11. **Broken POM Encapsulation & Limited Test Coverage**
    - *Impact:* `LoginTest.invalidLogin()` queried `page.locator("[data-test='error']")` directly instead of calling `LoginPage`; `ProductsPage` and `CartPage` lacked multi-item, badge count, removal, and checkout navigation methods; only 3 basic tests existed.
    - *Fix Added:* Added `isErrorVisible()`, `getErrorMessage()`, `isOnLoginPage()` to `LoginPage`; `isOnProductsPage()`, `getPageTitle()`, `addProductToCart(String)`, `getCartBadgeCount()` to `ProductsPage`; `getProductNames()`, `getCartItemCount()`, `isProductInCart(String)`, `removeProduct(String)`, `continueShopping()`, `clickCheckout()` to `CartPage`; and expanded tests (`lockedOutUserLogin`, `emptyCredentialsLogin`, `addMultipleProductsToCart`, `removeProductFromCart`).

### C. Environment / Machine Observations
12. **`java` and `mvn` Missing from System `PATH` / `JAVA_HOME` Unset**
    - *Observation:* In the default shell environment, `java` and `mvn` were not on `PATH` and `JAVA_HOME` was unset.
    - *Available JDK Located:* Eclipse Temurin OpenJDK `25.0.4.1` LTS (`java.exe` and `javac.exe`) is bundled inside `%USERPROFILE%\.antigravity-ide\extensions\redhat.java-1.58.0-win32-x64\jre\25.0.4.1-win32-x86_64`.
    - *Playwright Browser Binaries:* Playwright `1.64.0` required Chromium `v1248` (not yet present in `%LOCALAPPDATA%\ms-playwright`), which was downloaded during the baseline test run.
13. **Note on `src/main/java` and `src/main/resources`**
    - Standard Maven projects separate application source (`src/main/java`) from test code (`src/test/java`). Because this repository is purely a test automation suite, keeping framework classes under `src/test/java` and resources under `src/test/resources` is intentional and standard practice.
