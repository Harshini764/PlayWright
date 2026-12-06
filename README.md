# Playwright Java E-Commerce Testing

Automated UI testing project built with **Java**, **Maven**, **Playwright**, and **TestNG** using the **Page Object Model (POM)** against [SauceDemo](https://www.saucedemo.com/).

## Tech Stack

| Component | Version / Detail |
| :--- | :--- |
| **Language** | Java 17+ (`maven.compiler.release=17`) |
| **Build Tool** | Apache Maven (`3.9.9` via Maven Wrapper `mvnw` / `mvnw.cmd`) |
| **Browser Automation** | Microsoft Playwright for Java (`1.64.0`) |
| **Test Framework** | TestNG (`7.11.0`) |
| **Logging** | SLF4J API + SLF4J Simple (`2.0.16`) |
| **Design Pattern** | Page Object Model (`base`, `config`, `pages`, `tests`) |

---

## Project Structure

```text
PlayWright/
├── .github/
│   └── workflows/
│       └── ci.yml                       # GitHub Actions CI pipeline
├── .mvn/
│   └── wrapper/
│       ├── maven-wrapper.jar
│       └── maven-wrapper.properties     # Pins Apache Maven 3.9.9
├── docs/
│   ├── LEARNING_GUIDE.md                # End-to-end learning guide & exercises
│   └── MISSING_ITEMS_AND_BUILD_AUDIT.md # Audit of gaps found and build additions
├── public/
│   └── index.html                       # Static project overview page
├── src/
│   └── test/
│       ├── java/
│       │   ├── base/
│       │   │   └── BaseTest.java        # Playwright/Browser/Page lifecycle & failure screenshots
│       │   ├── config/
│       │   │   └── ConfigReader.java    # Reads config.properties + -D JVM overrides
│       │   ├── pages/
│       │   │   ├── LoginPage.java       # Login page locators & actions
│       │   │   ├── ProductsPage.java    # Inventory catalog locators & actions
│       │   │   └── CartPage.java        # Shopping cart locators & actions
│       │   └── tests/
│       │       ├── LoginTest.java       # Authentication test cases
│       │       └── CartTest.java        # Shopping cart test cases
│       └── resources/
│           ├── config.properties        # Default runtime settings
│           └── simplelogger.properties  # SLF4J Simple formatting & log level
├── .gitignore
├── mvnw                                 # Unix/macOS Maven Wrapper script
├── mvnw.cmd                             # Windows Maven Wrapper script
├── pom.xml                              # Maven POM with Compiler, Surefire, Exec plugins
├── README.md
└── testng.xml                           # TestNG suite definition
```

---

## Prerequisites

1. **JDK 17 or higher** installed and `JAVA_HOME` configured.
   - If you use **Antigravity IDE / VS Code** with the Red Hat Java extension and do not have a global JDK on `PATH`, you can point `JAVA_HOME` to the bundled Temurin JDK in PowerShell:
     ```powershell
     $env:JAVA_HOME = "$env:USERPROFILE\.antigravity-ide\extensions\redhat.java-1.58.0-win32-x64\jre\25.0.4.1-win32-x86_64"
     ```
2. **Maven**: Not required globally — use the included Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on Linux/macOS).

---

## Quick Start

### 1. Install Playwright Browsers (first-time setup)

```powershell
# Windows (install Chromium only, fastest)
.\mvnw.cmd exec:java -Dexec.args="install chromium"

# Or install all browsers (Chromium, Firefox, WebKit)
.\mvnw.cmd exec:java -Dexec.args="install"
```

```bash
# Linux / macOS
./mvnw exec:java -Dexec.args="install chromium"
```

### 2. Run All Tests

```powershell
# Headless mode (default, CI-friendly)
.\mvnw.cmd clean test

# Headed mode (opens visible browser window)
.\mvnw.cmd test -Dheadless=false

# Headed mode with slow-motion (300ms per action) for visual learning/debugging
.\mvnw.cmd test -Dheadless=false -DslowMo=300
```

### 3. Run Against Different Browsers

```powershell
.\mvnw.cmd test -Dbrowser=chromium
.\mvnw.cmd test -Dbrowser=firefox
.\mvnw.cmd test -Dbrowser=webkit
```

### 4. Run a Single Test Class or Method

```powershell
.\mvnw.cmd test -Dtest=LoginTest
.\mvnw.cmd test -Dtest=CartTest#addProductToCart
```

---

## Configuration

Settings in [`src/test/resources/config.properties`](src/test/resources/config.properties) can be overridden at runtime with Maven `-D` flags:

| Property | `-D` Flag | Default | Description |
| :--- | :--- | :--- | :--- |
| `base.url` | `-DbaseUrl` | `https://www.saucedemo.com/` | Target application URL |
| `browser` | `-Dbrowser` | `chromium` | Browser engine (`chromium`, `firefox`, `webkit`) |
| `headless` | `-Dheadless` | `true` | Run browser without UI window |
| `slow.mo` | `-DslowMo` | `0` | Delay in ms between Playwright actions |
| `timeout.ms` | `-DtimeoutMs` | `30000` | Default Playwright action/wait timeout in ms |
| `screenshot.on.failure` | `-DscreenshotOnFailure` | `true` | Save PNG screenshots to `target/screenshots/` on failure |

---

## Reports & Artifacts

After running `.\mvnw.cmd test`:

- **TestNG HTML Report**: `target/surefire-reports/index.html`
- **Emailable Summary**: `target/surefire-reports/emailable-report.html`
- **JUnit/Surefire XML**: `target/surefire-reports/TEST-TestSuite.xml`
- **Failure Screenshots**: `target/screenshots/<testMethod>.png` (generated when a test fails)

---

## Documentation

- [**Learning Guide & More**](docs/LEARNING_GUIDE.md) — Deep dive into Maven, Playwright Java, TestNG lifecycle, Page Object Model, debugging tools (Inspector, Codegen, Trace Viewer), and practice exercises.
- [**Missing Items & Build Audit**](docs/MISSING_ITEMS_AND_BUILD_AUDIT.md) — Detailed list of missing project/build/environment items discovered in the initial repository and how each was resolved.
- [**Branching Strategy (GitFlow-Lite)**](docs/BRANCHING_STRATEGY.md) — Branch hierarchy (`main`, `dev`, `feature/*`, `fix/*`, `docs/*`), commit conventions, CI triggers, and PR rules.
- [**Contributing Guide**](CONTRIBUTING.md) — Quick workflow checklist for contributors.
