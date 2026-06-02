package com.selenium.framework.pages.controls;

import com.selenium.framework.config.ConfigReader;
import com.selenium.framework.pages.BasePage;
import com.selenium.framework.utils.CookieUtils;
import org.openqa.selenium.Cookie;

import java.util.Set;

/**
 * Page object demonstrating Selenium's cookie management API.
 *
 * <p><b>Selenium Cookie API overview:</b><br>
 * Selenium exposes the browser's cookie jar through {@code driver.manage()}.
 * This lets automation tests:
 * <ul>
 *   <li><b>Inject session cookies</b> — log in by adding a valid session cookie
 *       directly, bypassing the login UI (much faster than filling the form).</li>
 *   <li><b>Read cookies</b> — verify that analytics/tracking cookies are set
 *       correctly, or that a "Remember Me" cookie persists after login.</li>
 *   <li><b>Delete cookies</b> — simulate logout or verify that cookies are
 *       cleared after a user action.</li>
 * </ul>
 * </p>
 *
 * <p><b>Cookie scoping rules:</b>
 * <ul>
 *   <li>The browser must already be on the cookie's domain before
 *       adding or reading it. Navigate to the site first.</li>
 *   <li>{@code Secure} cookies are only transmitted over HTTPS.</li>
 *   <li>{@code HttpOnly} cookies are not readable by JavaScript
 *       ({@code document.cookie}) but are accessible via the WebDriver API.</li>
 *   <li>Cookies are scoped to an origin — you cannot read cookies from
 *       {@code example.com} while on {@code other.com}.</li>
 * </ul>
 * </p>
 *
 * <p><b>Target site:</b> https://the-internet.herokuapp.com (any page on this domain)</p>
 *
 * @see CookieUtils
 * @see Cookie
 */
public class CookiePage extends BasePage {

    /** Navigate to any page on the-internet domain so cookie operations are in scope. */
    private static final String URL = ConfigReader.getBaseUrl();

    // ── Navigation ────────────────────────────────────────────────────────────

    /**
     * Navigates to the base URL to ensure the browser is on the correct domain
     * before performing any cookie operations.
     *
     * <p><b>Why this is required:</b> Selenium only allows cookie operations for
     * the domain currently loaded in the browser. Attempting to add a cookie for
     * {@code the-internet.herokuapp.com} while on {@code about:blank} will fail.</p>
     */
    public void goToPage() {
        navigateTo(URL);
    }

    // ── Cookie creation ───────────────────────────────────────────────────────

    /**
     * Adds a simple session cookie (no expiry) with the given name and value.
     *
     * <p>A session cookie is discarded when the browser session ends (tab/window close).</p>
     *
     * @param name  the cookie name
     * @param value the cookie value
     */
    public void addSimpleCookie(String name, String value) {
        log.info("Adding cookie: {}={}", name, value);
        CookieUtils.addCookie(name, value);
    }

    /**
     * Adds a {@link Cookie} object directly.
     *
     * <p>Use the {@link Cookie.Builder} for full control over domain, path, secure,
     * httpOnly, and expiry:
     * <pre>{@code
     *   Cookie c = new Cookie.Builder("sessionId", "abc123")
     *       .domain(".herokuapp.com")
     *       .path("/")
     *       .isSecure(true)
     *       .isHttpOnly(true)
     *       .build();
     * }</pre>
     * </p>
     *
     * @param cookie the fully specified {@link Cookie} to add
     */
    public void addCookieObject(Cookie cookie) {
        log.info("Adding cookie object: {}", cookie.getName());
        CookieUtils.addCookie(cookie);
    }

    // ── Cookie reading ────────────────────────────────────────────────────────

    /**
     * Returns the value of the named cookie, or {@code null} if it does not exist.
     *
     * @param name the cookie name
     * @return the cookie value string, or {@code null}
     */
    public String getCookieValue(String name) {
        String value = CookieUtils.getCookieValue(name).orElse(null);
        log.info("Cookie '{}' value: {}", name, value);
        return value;
    }

    /**
     * Returns all cookies currently set for this domain.
     *
     * @return set of {@link Cookie} objects
     */
    public Set<Cookie> getAllCookies() {
        Set<Cookie> cookies = CookieUtils.getAllCookies();
        log.info("Total cookies: {}", cookies.size());
        return cookies;
    }

    /**
     * Returns the total number of cookies set for this domain.
     *
     * @return cookie count
     */
    public int getCookieCount() {
        return CookieUtils.getCookieCount();
    }

    /**
     * Returns {@code true} if a cookie with the given name exists.
     *
     * @param name the cookie name to check
     * @return {@code true} if the cookie exists
     */
    public boolean cookieExists(String name) {
        return CookieUtils.cookieExists(name);
    }

    // ── Cookie deletion ───────────────────────────────────────────────────────

    /**
     * Deletes the cookie with the given name.
     *
     * @param name the name of the cookie to remove
     */
    public void deleteCookie(String name) {
        log.info("Deleting cookie: {}", name);
        CookieUtils.deleteCookie(name);
    }

    /**
     * Removes all cookies for the current domain.
     *
     * <p>Useful for simulating a logged-out state or resetting browser state
     * between test scenarios without relaunching the browser.</p>
     */
    public void deleteAllCookies() {
        log.info("Deleting all cookies");
        CookieUtils.deleteAllCookies();
    }

    // ── Cookie modification ───────────────────────────────────────────────────

    /**
     * Updates the value of an existing cookie.
     *
     * <p>The WebDriver API has no direct update method — this is implemented
     * internally as delete + re-add with the same metadata.</p>
     *
     * @param name     the name of the cookie to update
     * @param newValue the new value to set
     */
    public void updateCookie(String name, String newValue) {
        log.info("Updating cookie '{}' to value: {}", name, newValue);
        CookieUtils.updateCookieValue(name, newValue);
    }
}
