package com.selenium.framework.driver;

import com.selenium.framework.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory responsible for creating and configuring {@link WebDriver} instances.
 *
 * <p><b>Supported browsers:</b> Chrome, Firefox, Edge, Safari, Remote (Grid / cloud).</p>
 *
 * <p><b>Key Selenium concepts demonstrated here:</b>
 * <ul>
 *   <li><b>Browser Options</b> – Each browser exposes its own {@code Options} class
 *       ({@link ChromeOptions}, {@link FirefoxOptions}, etc.) that lets you pass
 *       command-line arguments, set preferences, and configure capabilities.</li>
 *   <li><b>WebDriverManager</b> – Automatically downloads and configures the correct
 *       browser driver binary (chromedriver, geckodriver, …) without manual setup.</li>
 *   <li><b>RemoteWebDriver</b> – Sends commands over HTTP to a Selenium Grid hub or
 *       cloud provider (BrowserStack, Sauce Labs) instead of a local binary.</li>
 *   <li><b>Timeouts</b> – Three timeout categories apply per {@link WebDriver}:
 *       <ol>
 *         <li>Implicit wait – waits up to N seconds on every {@code findElement}.</li>
 *         <li>Page load timeout – max time for {@code driver.get()} to complete.</li>
 *         <li>Script timeout – max time for {@code executeAsyncScript} to call back.</li>
 *       </ol>
 *   </li>
 *   <li><b>Page Load Strategy</b> – Controls when {@code driver.get()} returns:
 *       {@code NORMAL} (full load), {@code EAGER} (DOM ready), or {@code NONE}
 *       (immediate).</li>
 *   <li><b>Headless mode</b> – Runs without a visible browser window, ideal for CI/CD.
 *       Chrome/Edge use {@code --headless=new} (modern renderer); Firefox uses
 *       {@code --headless}.</li>
 * </ul>
 * </p>
 *
 * <p><b>Usage:</b></p>
 * <pre>{@code
 * // Typically called from Cucumber Hooks @Before:
 * WebDriver driver = DriverFactory.createDriver();
 * // driver is also stored in DriverManager for thread-safe access
 * }</pre>
 *
 * @see DriverManager
 * @see ConfigReader
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    /** Utility class — no instantiation. */
    private DriverFactory() {}

    // ── Public entry point ────────────────────────────────────────────────────

    /**
     * Creates a fully configured {@link WebDriver} for the browser specified in
     * {@code config.properties} (or the {@code browser} system property).
     *
     * <p>After creation the driver is stored in {@link DriverManager} so that any
     * class on the same thread can access it without passing it around.</p>
     *
     * @return the newly created and configured {@link WebDriver}
     * @throws IllegalArgumentException if the browser name is not recognised
     */
    public static WebDriver createDriver() {
        return createDriver(ConfigReader.getBrowser());
    }

    /**
     * Creates a fully configured {@link WebDriver} for an explicitly given browser,
     * bypassing {@code config.properties}/{@code -Dbrowser}.
     *
     * <p>Used by {@link com.selenium.tests.hooks.Hooks#setUp} when a scenario or
     * feature carries a recognised browser tag (e.g. {@code @firefox}), so that
     * different scenarios running on different parallel threads can each launch a
     * different browser.</p>
     *
     * @param browser the browser name (chrome, firefox, edge, safari, remote)
     * @return the newly created and configured {@link WebDriver}
     * @throws IllegalArgumentException if the browser name is not recognised
     */
    public static WebDriver createDriver(String browser) {
        boolean headless = ConfigReader.isHeadless();

        log.info("Creating [{}] driver  headless={}  thread={}",
                browser, headless, Thread.currentThread().getName());

        WebDriver driver = switch (browser) {
            case "chrome"  -> createChrome(headless);
            case "firefox" -> createFirefox(headless);
            case "edge"    -> createEdge(headless);
            case "safari"  -> createSafari();
            case "remote"  -> createRemote();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: '" + browser
                    + "'. Valid values: chrome, firefox, edge, safari, remote");
        };

        applyTimeouts(driver);
        applyWindowSettings(driver, headless);

        // Register the driver on this thread so page objects can retrieve it
        DriverManager.setDriver(driver);
        return driver;
    }

    // ── Chrome ────────────────────────────────────────────────────────────────

    /**
     * Creates a Chrome browser with production-grade options.
     *
     * <p><b>ChromeOptions arguments explained:</b>
     * <ul>
     *   <li>{@code --headless=new} – Modern headless renderer (replaces legacy {@code --headless}).
     *       Renders pages identically to headed mode, supporting JavaScript, animations, and
     *       Web Workers.</li>
     *   <li>{@code --window-size=1920,1080} – Sets the virtual viewport in headless mode
     *       (maximise has no effect without a display).</li>
     *   <li>{@code --disable-notifications} – Suppresses the "Allow notifications?" popup
     *       that otherwise interrupts automation.</li>
     *   <li>{@code --no-sandbox} – Required in Docker/Linux CI containers where Chrome cannot
     *       create its kernel-level sandbox.</li>
     *   <li>{@code --disable-dev-shm-usage} – Forces Chrome to use {@code /tmp} rather than
     *       the limited shared-memory {@code /dev/shm} in containers.</li>
     *   <li>{@code --remote-allow-origins=*} – Required for ChromeDriver ≥ 111 to permit
     *       WebSocket connections from any origin.</li>
     *   <li>{@code --disable-gpu} – Disables hardware acceleration in headless mode
     *       (prevents rendering artefacts on some Linux systems).</li>
     *   <li>{@code --disable-extensions} – Prevents installed Chrome extensions from
     *       interfering with test pages.</li>
     *   <li>{@code --incognito} – Launches in private mode — no cached credentials,
     *       cookies, or stored state from previous sessions.</li>
     *   <li>{@code excludeSwitches: enable-automation} – Hides the "Chrome is controlled
     *       by automated software" info-bar (cosmetic).</li>
     *   <li>{@code useAutomationExtension: false} – Disables the ChromeDriver automation
     *       extension that can trigger bot-detection on some sites.</li>
     *   <li>Download preferences – Redirect downloaded files to {@code target/downloads}
     *       and suppress the Save-As dialog.</li>
     * </ul>
     * </p>
     *
     * @param headless {@code true} to run without a visible browser window
     * @return configured {@link ChromeDriver}
     */
    private static ChromeDriver createChrome(boolean headless) {
        // WebDriverManager auto-downloads the correct chromedriver binary.
        // It matches the installed Chrome version automatically.
        WebDriverManager.chromedriver().setup();

        ChromeOptions opts = new ChromeOptions();

        // ── Stability flags (always applied) ──────────────────────────────
        opts.addArguments(
                "--disable-notifications",     // no "Allow notifications?" popup
                "--no-sandbox",                // required in Docker / Linux CI
                "--disable-dev-shm-usage",     // avoid /dev/shm out-of-memory in containers
                "--remote-allow-origins=*",    // required by ChromeDriver ≥ 111
                "--disable-gpu",               // headless stability on Linux
                "--disable-extensions"         // prevent extension interference
        );

        // ── Headless mode ─────────────────────────────────────────────────
        if (headless) {
            // --headless=new: modern mode introduced in Chrome 112.
            // Renders the full page (unlike the deprecated bare --headless flag).
            opts.addArguments(
                    "--headless=new",
                    "--window-size="
                    + ConfigReader.getInt("browser.window.width",  1920) + ","
                    + ConfigReader.getInt("browser.window.height", 1080)
            );
        }

        // ── Suppress automation detection (optional) ──────────────────────
        // Some websites detect ChromeDriver and block automated traffic.
        opts.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        opts.setExperimentalOption("useAutomationExtension", false);

        // ── Download preferences ──────────────────────────────────────────
        // Redirect downloads to target/downloads; suppress the Save-As dialog.
        String downloadDir = ConfigReader.get("download.dir", "target/downloads");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir);
        prefs.put("download.prompt_for_download", false);
        prefs.put("safebrowsing.enabled", true);
        opts.setExperimentalOption("prefs", prefs);

        // ── Page Load Strategy ────────────────────────────────────────────
        opts.setPageLoadStrategy(resolvePageLoadStrategy());

        // ── Accept insecure (self-signed) SSL certificates ────────────────
        // Useful for test/staging environments with self-signed certs.
        opts.setAcceptInsecureCerts(true);

        return new ChromeDriver(opts);
    }

    // ── Firefox ───────────────────────────────────────────────────────────────

    /**
     * Creates a Firefox browser with production-grade options.
     *
     * <p><b>FirefoxOptions / GeckoDriver notes:</b>
     * <ul>
     *   <li>{@code --headless} – Firefox's headless flag (no {@code =new} variant).</li>
     *   <li>{@code FirefoxProfile} – Lets you set per-profile preferences such as
     *       disabling the native file picker, suppressing popups, or setting the
     *       default download directory.</li>
     *   <li>{@code browser.helperApps.neverAsk.saveToDisk} – MIME types that Firefox
     *       should download silently without the Save-As dialog.</li>
     *   <li>{@code dom.webnotifications.enabled: false} – Disables Web Push
     *       notifications at the profile level.</li>
     * </ul>
     * </p>
     *
     * @param headless {@code true} to run without a visible browser window
     * @return configured {@link FirefoxDriver}
     */
    private static FirefoxDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions opts = new FirefoxOptions();

        // ── Headless mode ─────────────────────────────────────────────────
        if (headless) {
            opts.addArguments("--headless");
            opts.addArguments("--width="  + ConfigReader.getInt("browser.window.width",  1920));
            opts.addArguments("--height=" + ConfigReader.getInt("browser.window.height", 1080));
        }

        // ── Firefox Profile preferences ───────────────────────────────────
        // FirefoxProfile stores user-specific settings that persist across the session.
        FirefoxProfile profile = new FirefoxProfile();

        // 0 = Desktop, 1 = Downloads folder, 2 = custom path
        profile.setPreference("browser.download.folderList", 2);
        profile.setPreference("browser.download.dir",
                ConfigReader.get("download.dir", "target/downloads"));

        // Suppress Save-As dialog for these MIME types
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk",
                "application/pdf,application/zip,text/csv,application/octet-stream");

        // Disable the built-in PDF viewer so PDF downloads trigger a file save
        profile.setPreference("pdfjs.disabled", true);

        // Suppress desktop notification popups
        profile.setPreference("dom.webnotifications.enabled", false);

        opts.setProfile(profile);

        // ── Page Load Strategy ────────────────────────────────────────────
        opts.setPageLoadStrategy(resolvePageLoadStrategy());
        opts.setAcceptInsecureCerts(true);

        return new FirefoxDriver(opts);
    }

    // ── Edge ──────────────────────────────────────────────────────────────────

    /**
     * Creates a Microsoft Edge browser (Chromium-based).
     *
     * <p>Edge shares the same Chromium engine as Chrome, so most {@link ChromeOptions}
     * arguments apply verbatim via {@link EdgeOptions}.</p>
     *
     * @param headless {@code true} to run without a visible browser window
     * @return configured {@link EdgeDriver}
     */
    private static EdgeDriver createEdge(boolean headless) {
        WebDriverManager.edgedriver().setup();

        EdgeOptions opts = new EdgeOptions();

        // Same stability flags as Chrome (shared Chromium engine)
        opts.addArguments(
                "--disable-notifications",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--remote-allow-origins=*",
                "--disable-gpu",
                "--disable-extensions"
        );

        if (headless) {
            // Edge also supports --headless=new since version 109
            opts.addArguments(
                    "--headless=new",
                    "--window-size="
                    + ConfigReader.getInt("browser.window.width",  1920) + ","
                    + ConfigReader.getInt("browser.window.height", 1080)
            );
        }

        opts.setPageLoadStrategy(resolvePageLoadStrategy());
        opts.setAcceptInsecureCerts(true);

        return new EdgeDriver(opts);
    }

    // ── Safari ────────────────────────────────────────────────────────────────

    /**
     * Creates a Safari browser (macOS only).
     *
     * <p><b>Safari prerequisites:</b>
     * <ol>
     *   <li>Enable "Allow Remote Automation" in Safari → Develop menu.
     *       The Develop menu must first be enabled via
     *       Safari Preferences → Advanced → Show Develop menu.</li>
     *   <li>safaridriver ships with macOS — no download needed.</li>
     *   <li>Safari does not support headless mode.</li>
     *   <li>Safari does not support running multiple sessions simultaneously
     *       (no parallel execution).</li>
     * </ol>
     * </p>
     *
     * @return configured {@link SafariDriver}
     */
    private static SafariDriver createSafari() {
        // No WebDriverManager needed — safaridriver is bundled with macOS
        SafariOptions opts = new SafariOptions();

        // Automatically accept alerts that appear during navigation
        opts.setAutomaticInspection(false);
        opts.setAutomaticProfiling(false);

        // Safari does not support PageLoadStrategy or insecure certs via options
        return new SafariDriver(opts);
    }

    // ── Remote WebDriver (Selenium Grid / Cloud) ──────────────────────────────

    /**
     * Creates a {@link RemoteWebDriver} connected to a Selenium Grid hub or
     * cloud testing platform (BrowserStack, Sauce Labs, LambdaTest, etc.).
     *
     * <p><b>How RemoteWebDriver works:</b>
     * Instead of launching a local browser binary, it sends WebDriver commands
     * as HTTP requests to the Grid hub URL. The hub routes each session to an
     * available Grid node that has the requested browser installed.</p>
     *
     * <p><b>Configuration (config.properties):</b>
     * <pre>
     *   browser=remote
     *   grid.url=http://localhost:4444
     *   remote.browser=chrome
     * </pre>
     * </p>
     *
     * <p><b>Starting a local Grid:</b>
     * <pre>{@code
     *   docker run -p 4444:4444 selenium/standalone-chrome:latest
     * }</pre>
     * </p>
     *
     * @return configured {@link RemoteWebDriver}
     * @throws RuntimeException if the grid URL is malformed
     */
    private static WebDriver createRemote() {
        String gridUrl      = ConfigReader.get("grid.url", "http://localhost:4444");
        String remoteBrowser = ConfigReader.get("remote.browser", "chrome").toLowerCase();
        boolean headless     = ConfigReader.isHeadless();

        log.info("Connecting to Selenium Grid at {} with browser={}",
                gridUrl, remoteBrowser);

        // Build browser-specific options to send as capabilities to the Grid node
        var opts = switch (remoteBrowser) {
            case "firefox" -> {
                FirefoxOptions fo = new FirefoxOptions();
                if (headless) fo.addArguments("--headless");
                yield fo;
            }
            case "edge" -> {
                EdgeOptions eo = new EdgeOptions();
                if (headless) eo.addArguments("--headless=new");
                yield eo;
            }
            default -> {
                // Default: Chrome
                ChromeOptions co = new ChromeOptions();
                co.addArguments("--no-sandbox", "--disable-dev-shm-usage",
                                "--remote-allow-origins=*");
                if (headless) co.addArguments("--headless=new");
                yield co;
            }
        };

        try {
            // RemoteWebDriver connects to the Grid hub via HTTP
            return new RemoteWebDriver(new URL(gridUrl), opts);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Applies the three WebDriver timeout settings from config.
     *
     * <p><b>Implicit Wait</b> – Set globally; affects every {@code findElement}
     * call. Keep at 0 when using explicit waits to avoid confusing timeout stacking.</p>
     *
     * <p><b>Page Load Timeout</b> – If the page doesn't fully load within this
     * duration, a {@code TimeoutException} is thrown.</p>
     *
     * <p><b>Script Timeout</b> – Used by {@code executeAsyncScript()}.
     * Regular {@code executeScript()} is synchronous and not subject to this timeout.</p>
     *
     * @param driver the {@link WebDriver} instance to configure
     */
    private static void applyTimeouts(WebDriver driver) {
        driver.manage().timeouts()
                // Implicit wait — set to 0; rely on explicit waits for stability
                .implicitlyWait(Duration.ofSeconds(
                        ConfigReader.getInt("implicit.wait", 0)))
                // Page load timeout — max wait for driver.get() to complete
                .pageLoadTimeout(Duration.ofSeconds(
                        ConfigReader.getInt("page.load.timeout", 30)))
                // Async script timeout — max wait for executeAsyncScript callback
                .scriptTimeout(Duration.ofSeconds(
                        ConfigReader.getInt("script.timeout", 30)));
    }

    /**
     * Maximises the browser window unless running headless
     * (headless mode sizes are set via {@code --window-size} argument).
     *
     * @param driver   the {@link WebDriver} instance to configure
     * @param headless {@code true} if running headless (skip maximise)
     */
    private static void applyWindowSettings(WebDriver driver, boolean headless) {
        if (!headless && ConfigReader.getBoolean("browser.maximize", true)) {
            // maximize() makes the window fill the available screen area.
            // In headless mode this has no effect; use --window-size instead.
            driver.manage().window().maximize();
        }
    }

    /**
     * Resolves the {@link PageLoadStrategy} from config.
     *
     * <p>Supported values ({@code page.load.strategy} property):
     * <ul>
     *   <li>{@code normal}  – wait until {@code document.readyState == "complete"}</li>
     *   <li>{@code eager}   – stop at {@code DOMContentLoaded} (faster but async
     *       resources may still be loading)</li>
     *   <li>{@code none}    – return immediately after the initial HTTP request
     *       (fastest; suitable when the page load itself is not the test concern)</li>
     * </ul>
     * </p>
     *
     * @return the resolved {@link PageLoadStrategy}
     */
    private static PageLoadStrategy resolvePageLoadStrategy() {
        return switch (ConfigReader.get("page.load.strategy", "normal").toLowerCase()) {
            case "eager" -> PageLoadStrategy.EAGER;
            case "none"  -> PageLoadStrategy.NONE;
            default      -> PageLoadStrategy.NORMAL;
        };
    }
}
