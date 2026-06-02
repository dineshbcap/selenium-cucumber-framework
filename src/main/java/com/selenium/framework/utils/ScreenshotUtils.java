package com.selenium.framework.utils;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for capturing browser screenshots.
 *
 * <p><b>Selenium screenshot capabilities:</b>
 * <ul>
 *   <li><b>Full-page screenshot</b> — cast the {@link org.openqa.selenium.WebDriver}
 *       to {@link TakesScreenshot} and call {@code getScreenshotAs(OutputType.X)}.</li>
 *   <li><b>Element screenshot</b> — cast a {@link WebElement} to {@link TakesScreenshot}
 *       (supported in Selenium 4). Captures only the element's bounding box,
 *       without the surrounding page.</li>
 * </ul>
 * </p>
 *
 * <p><b>Output types ({@link OutputType}):</b>
 * <ul>
 *   <li>{@link OutputType#FILE} — returns a {@code File} pointing to a temp PNG.
 *       Must be copied before the JVM deletes it.</li>
 *   <li>{@link OutputType#BYTES} — returns a {@code byte[]} suitable for attaching
 *       directly to Cucumber scenario reports.</li>
 *   <li>{@link OutputType#BASE64} — returns a Base64-encoded PNG string, useful
 *       for embedding in HTML reports.</li>
 * </ul>
 * </p>
 *
 * <p>Screenshots are saved under {@code screenshot.dir} (config) with a name that
 * includes the scenario name, thread ID, and a timestamp — making them unique
 * even during parallel execution.</p>
 *
 * @see TakesScreenshot
 * @see OutputType
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);

    /** Timestamp format embedded in screenshot filenames for easy sorting. */
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    /** Utility class — no instantiation. */
    private ScreenshotUtils() {}

    // ── Full-page screenshots ─────────────────────────────────────────────────

    /**
     * Captures a full-page screenshot and saves it to disk.
     *
     * <p>The filename includes the label, current thread name (for parallel runs),
     * and a millisecond timestamp to ensure uniqueness.</p>
     *
     * @param name a descriptive label for the screenshot (used in the filename)
     * @return the absolute path of the saved PNG file, or {@code null} on failure
     */
    public static String capture(String name) {
        String dir    = ConfigReader.get("screenshot.dir", "target/screenshots");
        String thread = Thread.currentThread().getName().replaceAll("[^a-zA-Z0-9]", "_");
        String file   = sanitize(name) + "_" + thread + "_"
                      + LocalDateTime.now().format(FMT) + ".png";
        Path dest = Paths.get(dir, file);

        try {
            Files.createDirectories(dest.getParent());

            // TakesScreenshot — every WebDriver implementation provides this interface.
            // Cast the driver to TakesScreenshot, then call getScreenshotAs().
            byte[] bytes = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);

            Files.write(dest, bytes);
            log.info("Screenshot saved: {}", dest.toAbsolutePath());
            return dest.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to save screenshot '{}': {}", name, e.getMessage());
            return null;
        }
    }

    /**
     * Captures a full-page screenshot as a byte array.
     *
     * <p>The byte array is suitable for attaching directly to a Cucumber scenario
     * report without writing to disk:</p>
     * <pre>{@code
     *   byte[] png = ScreenshotUtils.captureAsBytes();
     *   scenario.attach(png, "image/png", "Failure Screenshot");
     * }</pre>
     *
     * @return PNG bytes, or {@code null} if the driver cannot take a screenshot
     */
    public static byte[] captureAsBytes() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot as bytes: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Captures a full-page screenshot as a Base64-encoded string.
     *
     * <p>Base64 output can be embedded directly in HTML reports as an
     * {@code <img src="data:image/png;base64,…">} tag.</p>
     *
     * @return Base64-encoded PNG string, or {@code null} on failure
     */
    public static String captureAsBase64() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture screenshot as Base64: {}", e.getMessage());
            return null;
        }
    }

    // ── Element screenshots (Selenium 4) ─────────────────────────────────────

    /**
     * Captures a screenshot of a single {@link WebElement}.
     *
     * <p><b>Selenium 4 feature:</b> {@link WebElement} itself implements
     * {@link TakesScreenshot}. The resulting image contains only the element's
     * bounding box — not the full viewport. Ideal for visual regression tests
     * on individual components.</p>
     *
     * @param element the element to capture
     * @param name    a descriptive label for the screenshot file
     * @return the absolute path of the saved PNG file, or {@code null} on failure
     */
    public static String captureElement(WebElement element, String name) {
        String dir    = ConfigReader.get("screenshot.dir", "target/screenshots");
        String thread = Thread.currentThread().getName().replaceAll("[^a-zA-Z0-9]", "_");
        String file   = "element_" + sanitize(name) + "_" + thread + "_"
                      + LocalDateTime.now().format(FMT) + ".png";
        Path dest = Paths.get(dir, file);

        try {
            Files.createDirectories(dest.getParent());

            // WebElement also implements TakesScreenshot in Selenium 4.
            // This captures only the element's bounding rectangle.
            byte[] bytes = ((TakesScreenshot) element).getScreenshotAs(OutputType.BYTES);

            Files.write(dest, bytes);
            log.info("Element screenshot saved: {}", dest.toAbsolutePath());
            return dest.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to save element screenshot '{}': {}", name, e.getMessage());
            return null;
        }
    }

    /**
     * Captures a screenshot of a single {@link WebElement} as a byte array.
     *
     * @param element the element to capture
     * @return PNG bytes of the element screenshot, or {@code null} on failure
     */
    public static byte[] captureElementAsBytes(WebElement element) {
        try {
            return ((TakesScreenshot) element).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture element screenshot: {}", e.getMessage());
            return null;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Sanitises a screenshot label to be safe for use as a filename.
     *
     * @param name the raw label
     * @return label with non-alphanumeric characters replaced by underscores
     */
    private static String sanitize(String name) {
        return (name == null ? "screenshot" : name).replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}
