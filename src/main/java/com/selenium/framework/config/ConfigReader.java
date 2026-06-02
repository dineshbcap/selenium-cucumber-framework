package com.selenium.framework.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton properties reader that loads {@code config.properties} from the classpath
 * and exposes typed getters for every framework configuration value.
 *
 * <p><b>Override mechanism:</b> Every getter checks the JVM system property first,
 * then falls back to the properties file. This means any value can be overridden
 * from the Maven command line without touching the file:</p>
 * <pre>{@code
 *   mvn test -Dbrowser=firefox -Dbrowser.headless=true -Dexplicit.wait=20
 * }</pre>
 *
 * <p><b>Static initialiser:</b> Properties are loaded once when the class is first
 * referenced. This is safe for parallel execution because the {@code Properties}
 * object is read-only after initialisation.</p>
 *
 * @see com.selenium.framework.driver.DriverFactory
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);

    /** Loaded once at class-load time and then treated as read-only. */
    private static final Properties props = new Properties();

    static {
        // Load config.properties from the test classpath (src/test/resources/)
        try (InputStream in = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new RuntimeException(
                        "config.properties not found on classpath. "
                        + "Ensure it exists in src/test/resources/.");
            }
            props.load(in);
            log.info("Configuration loaded from config.properties");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    /** Utility class — no instantiation. */
    private ConfigReader() {}

    // ── Generic getters ───────────────────────────────────────────────────────

    /**
     * Returns the value of {@code key}, checking system properties first.
     *
     * @param key the property key
     * @return the string value
     * @throws RuntimeException if neither the system property nor the file property
     *                          provides a value for {@code key}
     */
    public static String get(String key) {
        String val = System.getProperty(key, props.getProperty(key));
        if (val == null) {
            throw new RuntimeException(
                    "Required property '" + key + "' not found in config.properties "
                    + "and not provided as a -D system property.");
        }
        return val.trim();
    }

    /**
     * Returns the value of {@code key}, or {@code defaultValue} if not found.
     *
     * @param key          the property key
     * @param defaultValue fallback value
     * @return the resolved string value
     */
    public static String get(String key, String defaultValue) {
        return System.getProperty(key, props.getProperty(key, defaultValue)).trim();
    }

    /**
     * Returns the integer value of {@code key}, or {@code def} if not found.
     *
     * @param key the property key
     * @param def fallback integer value
     * @return the resolved integer value
     * @throws NumberFormatException if the property value is not a valid integer
     */
    public static int getInt(String key, int def) {
        return Integer.parseInt(get(key, String.valueOf(def)));
    }

    /**
     * Returns the boolean value of {@code key}, or {@code def} if not found.
     *
     * <p>Parses {@code "true"} (case-insensitive) as {@code true};
     * any other string value (including {@code "1"} or {@code "yes"}) returns
     * {@code false} — consistent with {@link Boolean#parseBoolean}.</p>
     *
     * @param key the property key
     * @param def fallback boolean value
     * @return the resolved boolean value
     */
    public static boolean getBoolean(String key, boolean def) {
        return Boolean.parseBoolean(get(key, String.valueOf(def)));
    }

    // ── Convenience getters ───────────────────────────────────────────────────

    /**
     * Returns the target browser name in lower-case (e.g. {@code "chrome"}).
     * Defaults to {@code "chrome"} if not configured.
     *
     * @return browser name
     */
    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase();
    }

    /**
     * Returns the base URL for the-internet.herokuapp.com test site.
     *
     * @return base URL string
     */
    public static String getBaseUrl() {
        return get("base.url");
    }

    /**
     * Returns the base URL for the DemoQA test site.
     *
     * @return DemoQA URL string
     */
    public static String getDemoQaUrl() {
        return get("demoqa.url");
    }

    /**
     * Returns {@code true} if the browser should run in headless mode.
     * Defaults to {@code false} (headed).
     *
     * @return {@code true} for headless execution
     */
    public static boolean isHeadless() {
        return getBoolean("browser.headless", false);
    }

    /**
     * Returns the Selenium Grid hub URL for remote execution.
     *
     * @return grid URL string
     */
    public static String getGridUrl() {
        return get("grid.url", "http://localhost:4444");
    }

    /**
     * Returns the download directory path for browser file downloads.
     *
     * @return download directory path
     */
    public static String getDownloadDir() {
        return get("download.dir", "target/downloads");
    }
}
