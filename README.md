# Selenium Cucumber BDD Framework

A reference-grade **Selenium 4 + Cucumber 7 + TestNG 7** automation framework covering
every major WebDriver concept — locator strategies, waits, Actions API, alerts,
frames, windows/tabs, cookies, storage, screenshots, and multi-browser/remote
execution — driven entirely by Gherkin feature files with full JavaDoc on every
class and method.

---

## Tech Stack

| Component            | Version | Purpose                                    |
|-----------------------|---------|---------------------------------------------|
| Java                  | 24      | Language / runtime                          |
| Selenium              | 4.18.1  | Browser automation                          |
| WebDriverManager      | 5.8.0   | Auto-downloads/matches browser driver binaries |
| Cucumber              | 7.15.0  | BDD / Gherkin step execution                |
| TestNG                | 7.9.0   | Test runner, parallel data provider         |
| ExtentReports         | 5.1.1   | Rich HTML test reports                      |
| extentreports-cucumber7-adapter | 1.14.0 | Cucumber ↔ ExtentReports bridge  |
| Log4j2                | 2.22.1  | Logging                                     |
| AssertJ               | 3.25.3  | Fluent assertions                           |
| Maven                 | —       | Build tool                                  |

---

## Project Structure

```
src/main/java/com/selenium/framework/
├── config/
│   └── ConfigReader.java          # Loads config.properties; -D system props always win
├── driver/
│   ├── DriverFactory.java         # Builds Chrome/Firefox/Edge/Safari/Remote WebDriver
│   └── DriverManager.java         # ThreadLocal<WebDriver> — thread-safe parallel execution
├── pages/
│   ├── BasePage.java              # POM base: find/click/type/wait/alert/frame/window/cookie helpers
│   └── controls/                  # One Page Object per UI control (21 classes)
└── utils/
    ├── WaitUtils.java             # Explicit + FluentWait wrappers
    ├── ActionUtils.java           # Actions API — hover, drag-drop, keyboard chords, scroll
    ├── JavaScriptUtils.java       # JS-executor fallbacks: click, scroll, localStorage/sessionStorage
    ├── CookieUtils.java           # Cookie CRUD
    ├── BrowserUtils.java          # Window/tab handles, navigation, window sizing
    └── ScreenshotUtils.java       # Full-page + element-level screenshot capture

src/test/java/com/selenium/tests/
├── runners/
│   ├── ParallelRunner.java        # Default: parallel scenario execution (TestNG DataProvider)
│   └── SingleRunner.java          # Sequential single-browser execution (-Psingle)
├── hooks/
│   └── Hooks.java                 # @Before launches browser, @After/@AfterStep capture failures
└── stepdefs/                      # One step-definition class per feature (21 classes)

src/test/resources/
├── features/                      # 21 .feature files — one per UI control category
├── config.properties              # Central configuration (browser, timeouts, URLs, etc.)
├── log4j2.xml                     # Logging configuration
└── extent-config.xml / extent.properties   # ExtentReports theme/output configuration

testng.xml            # Suite for SingleRunner (-Psingle profile)
testng-parallel.xml   # Suite for ParallelRunner (default profile)
pom.xml
```

---

## Selenium Concepts Covered

- **All 8 locator strategies** — `id`, `name`, `className`, `tagName`, `linkText`,
  `partialLinkText`, `css`, `xpath` (`locator_strategy.feature`)
- **PageFactory** — `@FindBy`, `@FindBys` (AND), `@FindAll` (OR), lazy proxy elements
- **Waits** — implicit, explicit (`WebDriverWait`), and `FluentWait` with custom polling
- **Actions API** — hover, double-click, right-click, drag-and-drop, keyboard chords, scrolling
- **Select class** — dropdowns and multi-selects (by visible text / value / index)
- **Alerts** — `alert()`, `confirm()`, `prompt()` — accept, dismiss, send keys
- **Frames** — switch by locator, index, or name/id; nested frames; `parentFrame()` / `defaultContent()`
- **Windows & tabs** — handle switching, `WindowType.TAB` / `WindowType.WINDOW` (Selenium 4 `newWindow()`)
- **Cookies** — add / read / update / delete (full CRUD)
- **Browser storage** — `localStorage` / `sessionStorage` via `JavascriptExecutor`
- **Navigation** — URL navigation, back/forward/refresh, browser history
- **Window management** — maximize, set size, position
- **Screenshots** — full-page and single-element capture, auto-attached to reports on failure
- **JavaScript execution** — JS click, scroll-into-view, storage manipulation
- **Multi-browser support** — Chrome, Firefox, Edge, Safari
- **Remote WebDriver** — Selenium Grid / cloud providers (BrowserStack, Sauce Labs, LambdaTest)
- **Page Load Strategy** — `normal` / `eager` / `none`
- **Browser profiles & preferences** — headless mode, download directory, notification suppression

---

## Feature Coverage

| Feature file | Covers |
|---|---|
| `alert.feature` | JS `alert`/`confirm`/`prompt` dialogs |
| `browser_storage.feature` | localStorage / sessionStorage |
| `button.feature` | Button clicks |
| `checkbox.feature` | Checkbox check/uncheck |
| `cookie.feature` | Cookie CRUD |
| `date_picker.feature` | Date picker widgets |
| `drag_and_drop.feature` | Drag-and-drop interactions |
| `dropdown.feature` | Native `<select>` dropdowns |
| `file_upload.feature` | File upload dialogs |
| `form.feature` | Form submission |
| `hover.feature` | Mouse hover / tooltips |
| `iframe.feature` | Frame switching (incl. nested) |
| `keyboard.feature` | Keyboard actions (tab, enter, escape, arrows) |
| `locator_strategy.feature` | All 8 `By` locator strategies |
| `multi_select.feature` | Multi-select lists |
| `navigation.feature` | URL nav, history, refresh |
| `radio_button.feature` | Radio button groups |
| `scroll.feature` | Page/element scrolling |
| `table.feature` | Table data reading/sorting |
| `text_input.feature` | Text field input |
| `window_tab.feature` | Window/tab open, switch, close |

Test sites used: [the-internet.herokuapp.com](https://the-internet.herokuapp.com) and
[demoqa.com](https://demoqa.com) (configurable via `config.properties`).

---

## Prerequisites

- **Java 24** (or adjust `java.version` / `maven.compiler.release` in `pom.xml`)
- **Maven 3.8+**
- A browser installed locally for the target you're running (Chrome/Firefox/Edge/Safari) —
  driver binaries are downloaded automatically by WebDriverManager
- **Safari only:** enable *Safari → Develop → Allow Remote Automation*
  (Develop menu itself must first be enabled in Safari → Settings → Advanced)

---

## Running the Tests

```bash
# Parallel execution (default) — testng-parallel.xml, 4 threads
mvn test

# Sequential single-browser run (-Psingle profile) — testng.xml
mvn test -Psingle

# Choose browser (chrome | firefox | edge | safari | remote)
mvn test -Dbrowser=firefox

# Headless mode
mvn test -Dbrowser.headless=true
# or use the CI-oriented profile, which sets headless=true automatically
mvn test -Pheadless

# Filter scenarios by tag
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@cookie or @navigation"

# Combine overrides
mvn test -Dbrowser=firefox -Dbrowser.headless=true -Dexplicit.wait=20
```

Any key in `config.properties` can be overridden with a matching `-D` system property
at runtime — no file edits required.

### Maven profiles

| Profile | Suite file | Behaviour |
|---|---|---|
| *(default)* | `testng-parallel.xml` | Parallel — each scenario on its own thread/browser |
| `single` | `testng.xml` | Sequential — one browser, one thread |
| `headless` | `testng-parallel.xml` | Parallel + forces `browser.headless=true` (CI) |

### Tagging scenarios to a specific browser

Tag a feature or scenario with `@chrome`, `@firefox`, `@edge`, `@safari`, or `@remote`
to force that browser for it, overriding `config.properties`/`-Dbrowser` — letting
different scenarios in the same parallel run target different browsers. `Hooks`
also guarantees Safari scenarios never run concurrently with any other browser
session (Safari's native dialog handling requires exclusivity).

---

## Configuration (`src/test/resources/config.properties`)

| Key | Default | Notes |
|---|---|---|
| `browser` | `chrome` | `chrome` \| `firefox` \| `edge` \| `safari` \| `remote` |
| `browser.headless` | `false` | Chrome/Edge use `--headless=new`, Firefox uses `--headless` |
| `browser.maximize` | `true` | Ignored when headless (use window width/height instead) |
| `base.url` | the-internet.herokuapp.com | Primary test site |
| `demoqa.url` | demoqa.com | React-widget test site (date pickers, forms, drag-drop) |
| `implicit.wait` | `0` | Kept at 0 — framework relies on explicit waits |
| `explicit.wait` | `15` | Default `WebDriverWait` / `FluentWait` timeout (seconds) |
| `page.load.timeout` | `30` | Max time for `driver.get()` |
| `script.timeout` | `30` | Max time for `executeAsyncScript` |
| `parallel.thread.count` | `4` | Concurrent browser threads |
| `screenshot.on.failure` | `true` | Auto-attach PNG to the Cucumber/Extent report on failure |
| `screenshot.dir` | `target/screenshots` | |
| `reports.dir` | `target/extent-reports` | |
| `grid.url` | `http://localhost:4444` | Selenium Grid / cloud hub URL (used when `browser=remote`) |
| `remote.browser` | `chrome` | Browser requested from the Grid node |
| `browser.window.width` / `.height` | `1920` / `1080` | Viewport size in headless mode |
| `page.load.strategy` | `normal` | `normal` \| `eager` \| `none` |
| `download.dir` | `target/downloads` | Redirects browser downloads, suppresses Save-As dialog |
| `safari.force.quit` | `true` | Force-quits Safari.app after each Safari scenario |

### Running against a local Selenium Grid

```bash
docker run -p 4444:4444 selenium/standalone-chrome:latest
mvn test -Dbrowser=remote -Dgrid.url=http://localhost:4444 -Dremote.browser=chrome
```

---

## Architecture Highlights

- **Thread-safe parallel execution** — `DriverManager` stores the `WebDriver` in a
  `ThreadLocal`, so each parallel TestNG thread gets an isolated browser session
  with zero shared state.
- **Fresh browser per scenario** — `Hooks.setUp` (`@Before`) launches a new driver
  for every scenario; `Hooks.tearDown` (`@After`) always quits it in a `finally`
  block, even if screenshot capture fails.
- **Config override chain** — `ConfigReader` checks `-D` JVM system properties
  before falling back to `config.properties`, so CI pipelines can override any
  setting without editing files.
- **Page Object Model** — every control has a dedicated `*Page` class extending
  `BasePage`, which centralizes all wait-wrapped Selenium interactions (find,
  click, type, alert, frame, window, cookie helpers) so step definitions stay
  declarative.
- **Automatic failure diagnostics** — on scenario or step failure, a screenshot
  is captured and embedded directly into the Cucumber/Extent HTML report.

---

## Reports & Logs

After a run:
- `target/cucumber-reports/cucumber.html` — Cucumber's built-in HTML report (parallel run)
- `target/extent-reports/` — ExtentReports themed HTML report (screenshots embedded on failure)
- `target/cucumber-reports/cucumber.json` / `cucumber.xml` — machine-readable output for CI
- Console output is controlled by `src/test/resources/log4j2.xml`

---

## Adding a New Feature/Control

1. Add `src/test/resources/features/<name>.feature` with Gherkin scenarios.
2. Add `src/main/java/.../pages/controls/<Name>Page.java` extending `BasePage`.
3. Add `src/test/java/.../stepdefs/<Name>StepDefs.java` implementing the Gherkin steps.
4. No runner changes needed — both runners pick up all step definitions via the
   `com.selenium.tests.stepdefs` glue package.
