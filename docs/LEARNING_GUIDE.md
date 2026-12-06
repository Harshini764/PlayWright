# Learning Guide: Playwright with Java, Maven & TestNG

This guide explains every layer of this automation framework so you can understand how the pieces fit together, debug issues confidently, and extend the suite with new tests.

---

## 1. How the Stack Fits Together

```text
  Maven (pom.xml + mvnw)
     │  Compiles Java 17 test classes & copies src/test/resources
     ▼
  Maven Surefire Plugin (testng.xml)
     │  Discovers & executes TestNG suite
     ▼
  TestNG (LoginTest, CartTest)
     │  Manages @BeforeClass / @BeforeMethod / @Test / @AfterMethod / @AfterClass
     ▼
  BaseTest + ConfigReader
     │  Initializes Playwright, Browser, BrowserContext, Page & failure screenshots
     ▼
  Page Objects (LoginPage, ProductsPage, CartPage)
     │  Encapsulate locators & user actions on SauceDemo
     ▼
  Playwright Driver + Browser (Chromium / Firefox / WebKit)
```

---

## 2. Maven & `pom.xml` Explained

Maven is both a **dependency manager** and a **build lifecycle runner**.

### Standard Directory Layout
- `src/test/java/` — Java test classes, page objects, base fixtures, config helpers.
- `src/test/resources/` — Non-Java files copied onto the test classpath (`config.properties`, `simplelogger.properties`).
- `target/` — Generated build output (`test-classes/`, `surefire-reports/`, `screenshots/`). Never commit `target/` to Git (handled by `.gitignore`).

### Key Sections in `pom.xml`
1. **`<properties>`**: Sets Java compilation level (`<maven.compiler.release>17</maven.compiler.release>`), UTF-8 encoding, dependency versions, and default test flags (`browser`, `headless`, `slowMo`, `baseUrl`).
2. **`<dependencies>`**:
   - `com.microsoft.playwright:playwright` — Playwright Java API + Node.js driver bundle.
   - `org.testng:testng` (`<scope>test</scope>`) — Test annotations, assertions (`Assert`), and runner.
   - `org.slf4j:slf4j-simple` (`<scope>test</scope>`) — Concrete SLF4J logger implementation used by TestNG and `BaseTest`.
3. **`<build><plugins>`**:
   - `maven-clean-plugin` — Deletes `target/` and `test-output/` on `clean`.
   - `maven-compiler-plugin` — Compiles Java sources targeting Java 17 bytecode.
   - `maven-surefire-plugin` — Runs TestNG via `testng.xml` and forwards `-D` properties into the forked test JVM.
   - `exec-maven-plugin` — Lets you invoke `com.microsoft.playwright.CLI` (`install`, `codegen`, `show-trace`) directly with Maven.

### Common Maven Commands
| Command | What it does |
| :--- | :--- |
| `.\mvnw.cmd clean compile test-compile` | Cleans `target/` and compiles test sources without running tests |
| `.\mvnw.cmd test` | Compiles and runs all tests defined in `testng.xml` |
| `.\mvnw.cmd test -Dheadless=false` | Runs tests with a visible browser window |
| `.\mvnw.cmd test -Dtest=LoginTest` | Runs only `LoginTest` |
| `.\mvnw.cmd exec:java -Dexec.args="codegen https://www.saucedemo.com/"` | Launches Playwright Codegen recorder |

---

## 3. Playwright Core Architecture

Playwright uses four main objects in a clear hierarchy:

1. **`Playwright`** (`Playwright.create()`)
   - Starts the background Playwright Node.js driver process. Expensive to create; create once per test class (`@BeforeClass`) or suite.
2. **`Browser`** (`playwright.chromium().launch(...)`)
   - Represents a single browser instance (Chromium, Firefox, or WebKit). Shared across tests in a class for speed.
3. **`BrowserContext`** (`browser.newContext()`)
   - An isolated incognito-like session (separate cookies, localStorage, sessionStorage). Creating a fresh `BrowserContext` per `@Test` in `@BeforeMethod` guarantees tests never leak login state into each other!
4. **`Page`** (`context.newPage()`)
   - A single browser tab inside that context.

### Locators & Strict Mode (Real Bug Lesson from This Repo!)
Playwright `Locator` objects are **lazy** and **strict by default**:
- **Auto-waiting**: Before clicking or reading text, Playwright waits for the element to be attached, visible, and stable.
- **Strict Mode**: Actions like `.click()` or `.textContent()` fail immediately with a `strict mode violation` if the selector matches **more than 1 element**.

**What happened in the original `CartTest.addProductToCart()`?**
1. `ProductsPage.openCart()` clicked `.shopping_cart_link` without waiting for `**/cart.html` to load.
2. `CartPage.getProductName()` queried `page.locator(".inventory_item_name")`.
3. Because `.inventory_item_name` also exists on the products page (6 products!), Playwright evaluated `.inventory_item_name` before the route transition settled and threw:
   `Error: strict mode violation: locator(".inventory_item_name") resolved to 6 elements`.

**How we fixed it:**
- In `ProductsPage.openCart()`, wait explicitly for the destination URL:
  ```java
  cartLink.click();
  page.waitForURL("**/cart.html");
  ```
- In `CartPage`, scope the locator to cart items only:
  ```java
  this.cartItemNames = page.locator(".cart_item .inventory_item_name");
  ```
- And when reading the first item name, call `cartItemNames.first().textContent()`, plus provide `getProductNames()` (`allTextContents()`) for multi-item verification.

### Recommended Locator Priority in Playwright
1. `data-test` / `data-testid` attributes: `page.locator("[data-test='error']")`
2. Accessible roles & labels: `page.getByRole(AriaRole.BUTTON, ...)` or `page.getByLabel(...)`
3. Stable IDs: `page.locator("#login-button")`
4. Scoped CSS selectors: `page.locator(".cart_item .inventory_item_name")`
5. Avoid brittle positional XPaths like `//div[3]/div[2]/button`.

---

## 4. TestNG Lifecycle & Assertions

TestNG controls setup, execution, and teardown order for every test class:

```text
@BeforeClass   setupBrowser()   -> Runs once per test class (launches Browser)
  @BeforeMethod setupPage()     -> Runs before EACH @Test (fresh Context & Page)
    @Test       validLogin()    -> Executes test + TestNG Assert checks
  @AfterMethod  closePage()     -> Captures failure screenshot (if failed) & closes Context
  @BeforeMethod setupPage()
    @Test       invalidLogin()
  @AfterMethod  closePage()
@AfterClass    closeBrowser()   -> Runs once after all tests in class (closes Browser & Playwright)
```

Notice `alwaysRun = true` on `@BeforeClass`, `@BeforeMethod`, `@AfterMethod`, and `@AfterClass` in `BaseTest.java`. This ensures cleanup still runs even if groups are filtered or a setup step fails, and null-checks prevent `NullPointerException` masking the real failure.

### `testng.xml`
[`testng.xml`](../testng.xml) defines the test suite executed by Maven Surefire. From here you can later add:
- `parallel="classes" thread-count="2"` for parallel execution
- `<groups>` (`smoke`, `regression`)
- `<listeners>` for custom reporting

---

## 5. Page Object Model (POM) Walkthrough

The Page Object Model separates **what a test verifies** from **how the UI is structured**:

- **Tests (`src/test/java/tests/`)** contain business scenarios and assertions (`Assert.assertEquals(...)`, `Assert.assertTrue(...)`). They should *not* contain CSS selectors.
- **Pages (`src/test/java/pages/`)** represent screens or components (`LoginPage`, `ProductsPage`, `CartPage`) and expose clear domain methods (`login(...)`, `addProductToCart(...)`, `getErrorMessage()`).
- **Base (`src/test/java/base/BaseTest.java`)** handles browser setup, teardown, and failure screenshots.
- **Config (`src/test/java/config/ConfigReader.java`)** resolves runtime settings cleanly (`-D` system property > `config.properties` > default).

**Example improvement made:**
Previously, `LoginTest.invalidLogin()` accessed `page.locator("[data-test='error']").textContent()` directly inside the test. Moving that locator into `LoginPage.getErrorMessage()` and `LoginPage.isErrorVisible()` means if SauceDemo ever changes `[data-test='error']`, you only update `LoginPage.java` in one place.

---

## 6. Debugging Tools & Techniques

### 1. Run with Visible Browser + Slow Motion
```powershell
.\mvnw.cmd test -Dheadless=false -DslowMo=500 -Dtest=CartTest#addProductToCart
```

### 2. Playwright Inspector (`PWDEBUG=1`)
Pause before every action and step through locators interactively:
```powershell
$env:PWDEBUG = "1"
.\mvnw.cmd test -Dheadless=false -Dtest=LoginTest#validLogin
Remove-Item Env:PWDEBUG
```

### 3. Record Tests with Codegen
Generate Playwright Java locators by clicking through the browser:
```powershell
.\mvnw.cmd exec:java -Dexec.args="codegen https://www.saucedemo.com/"
```

### 4. Failure Screenshots
When any `@Test` fails, `BaseTest.closePage(ITestResult result)` automatically saves a full-page screenshot to:
`target/screenshots/<testMethodName>.png`

### 5. Playwright Tracing (Optional Extension)
You can record full DOM snapshots, network requests, and console logs by adding `context.tracing().start(...)` in `BaseTest.setupPage()` and saving a `.zip` trace on failure, then viewing it with:
```powershell
.\mvnw.cmd exec:java -Dexec.args="show-trace target/traces/trace.zip"
```

---

## 7. Next Learning Exercises

Try extending this project with these hands-on exercises:

1. **Checkout Page & End-to-End Test**:
   - Create `CheckoutPage.java` (`fillCustomerInfo(first, last, zip)`, `finishOrder()`, `getConfirmationMessage()`).
   - Add an E2E test in `CartTest` (or a new `CheckoutTest`) that logs in, adds an item, opens cart, clicks `checkout` (`CartPage.clickCheckout()` is already ready!), completes checkout, and asserts `"Thank you for your order!"`.
2. **Data-Driven Login Tests with `@DataProvider`**:
   - Parameterize `LoginTest` using TestNG `@DataProvider` to test `standard_user`, `problem_user`, `performance_glitch_user`, and invalid credentials cleanly.
3. **Product Sorting Verification**:
   - Add a `sortBy(String option)` method in `ProductsPage` using `.product_sort_container` (`lohi`, `hilo`, `az`, `za`) and assert the product prices/names are sorted correctly.
4. **Playwright Trace on Failure**:
   - Update `BaseTest` to start `Tracing` before each test and export `target/traces/<method>.zip` only when `result.getStatus() == ITestResult.FAILURE`.
5. **Parallel Execution**:
   - Add `parallel="classes" thread-count="2"` to `testng.xml` and verify `LoginTest` and `CartTest` pass concurrently (`BaseTest` creates a separate `Browser` instance per test class, so class-level parallelism is already thread-safe!).
