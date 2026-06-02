package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.JavaScriptUtils;

/**
 * Page object demonstrating browser Web Storage API (localStorage and sessionStorage).
 *
 * <p><b>Web Storage vs Cookies:</b>
 * <table border="1">
 *   <tr><th>Feature</th><th>localStorage</th><th>sessionStorage</th><th>Cookie</th></tr>
 *   <tr><td>Capacity</td><td>~5–10 MB</td><td>~5–10 MB</td><td>~4 KB</td></tr>
 *   <tr><td>Lifetime</td><td>Persistent (until cleared)</td><td>Tab session</td><td>Configurable</td></tr>
 *   <tr><td>Sent with HTTP</td><td>No</td><td>No</td><td>Yes (every request)</td></tr>
 *   <tr><td>Accessible via JS</td><td>Yes</td><td>Yes</td><td>Only non-HttpOnly</td></tr>
 *   <tr><td>Scoping</td><td>Origin</td><td>Origin + Tab</td><td>Domain + Path</td></tr>
 * </table>
 * </p>
 *
 * <p><b>Selenium access method:</b><br>
 * Selenium has no native Web Storage API. Access is via JavaScript execution:
 * <pre>{@code
 *   // Write
 *   ((JavascriptExecutor) driver).executeScript(
 *       "localStorage.setItem('key', 'value');");
 *
 *   // Read
 *   String val = (String) ((JavascriptExecutor) driver).executeScript(
 *       "return localStorage.getItem('key');");
 *
 *   // Delete
 *   ((JavascriptExecutor) driver).executeScript(
 *       "localStorage.removeItem('key');");
 * }</pre>
 * </p>
 *
 * <p><b>Target site:</b> https://the-internet.herokuapp.com (any page)</p>
 *
 * @see JavaScriptUtils
 */
public class BrowserStoragePage extends BasePage {

    private static final String URL = ConfigReader.getBaseUrl();

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * Navigates to the base URL. Web storage is scoped to the origin, so the
     * browser must be on the correct domain before performing storage operations.
     */
    public void goToPage() {
        navigateTo(URL);
    }

    // ── localStorage operations ───────────────────────────────────────────────

    /**
     * Stores a key-value pair in {@code localStorage}.
     *
     * <p>{@code localStorage} persists across browser restarts and page reloads
     * until explicitly cleared. Scoped to the origin (protocol + domain + port).</p>
     *
     * @param key   the storage key
     * @param value the value to store
     */
    public void setLocalStorageItem(String key, String value) {
        log.info("localStorage.setItem({}, {})", key, value);
        JavaScriptUtils.setLocalStorage(key, value);
    }

    /**
     * Retrieves a value from {@code localStorage}.
     *
     * @param key the storage key
     * @return the stored value, or {@code null} if the key does not exist
     */
    public String getLocalStorageItem(String key) {
        String value = JavaScriptUtils.getLocalStorage(key);
        log.info("localStorage.getItem({}) → {}", key, value);
        return value;
    }

    /**
     * Removes a specific key from {@code localStorage}.
     *
     * @param key the key to remove
     */
    public void removeLocalStorageItem(String key) {
        log.info("localStorage.removeItem({})", key);
        JavaScriptUtils.removeLocalStorage(key);
    }

    /**
     * Clears all entries from {@code localStorage} for the current origin.
     *
     * <p>Use with caution in tests — this also removes any application state
     * stored by the web app, which may cause unexpected page behaviour.</p>
     */
    public void clearLocalStorage() {
        log.info("localStorage.clear()");
        JavaScriptUtils.clearLocalStorage();
    }

    /**
     * Returns the number of items in {@code localStorage}.
     *
     * @return the item count
     */
    public long getLocalStorageLength() {
        return JavaScriptUtils.getLocalStorageLength();
    }

    // ── sessionStorage operations ─────────────────────────────────────────────

    /**
     * Stores a key-value pair in {@code sessionStorage}.
     *
     * <p>{@code sessionStorage} is scoped to the current browser tab and is
     * automatically cleared when the tab is closed.</p>
     *
     * @param key   the storage key
     * @param value the value to store
     */
    public void setSessionStorageItem(String key, String value) {
        log.info("sessionStorage.setItem({}, {})", key, value);
        JavaScriptUtils.setSessionStorage(key, value);
    }

    /**
     * Retrieves a value from {@code sessionStorage}.
     *
     * @param key the storage key
     * @return the stored value, or {@code null} if the key does not exist
     */
    public String getSessionStorageItem(String key) {
        String value = JavaScriptUtils.getSessionStorage(key);
        log.info("sessionStorage.getItem({}) → {}", key, value);
        return value;
    }

    /**
     * Removes a specific key from {@code sessionStorage}.
     *
     * @param key the key to remove
     */
    public void removeSessionStorageItem(String key) {
        log.info("sessionStorage.removeItem({})", key);
        JavaScriptUtils.removeSessionStorage(key);
    }

    /**
     * Clears all entries from {@code sessionStorage} for the current tab.
     */
    public void clearSessionStorage() {
        log.info("sessionStorage.clear()");
        JavaScriptUtils.clearSessionStorage();
    }

    // ── Assertions helpers ────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the given key exists in {@code localStorage}.
     *
     * @param key the key to check
     * @return {@code true} if the key is present
     */
    public boolean localStorageKeyExists(String key) {
        return JavaScriptUtils.getLocalStorage(key) != null;
    }

    /**
     * Returns {@code true} if the given key exists in {@code sessionStorage}.
     *
     * @param key the key to check
     * @return {@code true} if the key is present
     */
    public boolean sessionStorageKeyExists(String key) {
        return JavaScriptUtils.getSessionStorage(key) != null;
    }
}
