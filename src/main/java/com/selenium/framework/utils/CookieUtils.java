package com.selenium.framework.utils;

import com.selenium.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

/**
 * Utility class for managing HTTP cookies via the Selenium WebDriver API.
 *
 * <p><b>What are cookies?</b><br>
 * Cookies are small key-value pairs stored by the browser and sent with every
 * HTTP request to the matching domain. They are used for session management
 * (keeping users logged in), personalisation, and tracking.</p>
 *
 * <p><b>Selenium cookie API overview:</b><br>
 * {@link WebDriver.Options} (returned by {@code driver.manage()}) exposes:
 * <ul>
 *   <li>{@code addCookie(Cookie)} — adds a cookie to the current domain.</li>
 *   <li>{@code getCookieNamed(name)} — retrieves a cookie by name.</li>
 *   <li>{@code getCookies()} — returns all cookies for the current domain.</li>
 *   <li>{@code deleteCookie(Cookie)} — removes a specific cookie.</li>
 *   <li>{@code deleteCookieNamed(name)} — removes a cookie by name.</li>
 *   <li>{@code deleteAllCookies()} — removes every cookie for the current domain.</li>
 * </ul>
 * </p>
 *
 * <p><b>Important restrictions:</b>
 * <ul>
 *   <li>Cookies can only be added/read for the domain that is currently open
 *       in the browser. Navigate to the target domain before calling these methods.</li>
 *   <li>{@code HttpOnly} cookies (those flagged as invisible to JavaScript) can
 *       be read and deleted via the WebDriver API but cannot be read by
 *       {@code document.cookie} in the browser.</li>
 *   <li>Cookies set with the {@code Secure} flag only travel over HTTPS.</li>
 * </ul>
 * </p>
 *
 * <p><b>Common use case — bypass login:</b>
 * <pre>{@code
 *   // 1. Log in once normally and save the session cookie
 *   Cookie session = CookieUtils.getCookie("JSESSIONID");
 *
 *   // 2. In subsequent scenarios, inject the cookie directly to skip the login page
 *   CookieUtils.addCookie(session);
 *   driver.navigate().refresh();
 * }</pre>
 * </p>
 *
 * @see Cookie
 * @see WebDriver.Options
 */
public class CookieUtils {

    private static final Logger log = LogManager.getLogger(CookieUtils.class);

    /** Utility class — no instantiation. */
    private CookieUtils() {}

    /**
     * Returns {@code driver.manage()} for the current thread's driver.
     *
     * @return the {@link WebDriver.Options} interface
     */
    private static WebDriver.Options manage() {
        return DriverManager.getDriver().manage();
    }

    // ── Add / create ──────────────────────────────────────────────────────────

    /**
     * Adds a {@link Cookie} to the browser for the current domain.
     *
     * <p>The browser must already be on the correct domain before calling this
     * method. For example, navigate to {@code https://example.com} before adding
     * a cookie scoped to {@code example.com}.</p>
     *
     * @param cookie the {@link Cookie} object to add
     */
    public static void addCookie(Cookie cookie) {
        log.debug("Adding cookie: name={} domain={}", cookie.getName(), cookie.getDomain());
        manage().addCookie(cookie);
    }

    /**
     * Creates and adds a simple name/value cookie for the current domain.
     *
     * <p>The cookie will be a session cookie (no expiry), scoped to the
     * current page's path ({@code /}) and domain.</p>
     *
     * @param name  the cookie name
     * @param value the cookie value
     */
    public static void addCookie(String name, String value) {
        Cookie cookie = new Cookie(name, value);
        log.debug("Adding simple cookie: {}={}", name, value);
        manage().addCookie(cookie);
    }

    /**
     * Creates and adds a cookie with a specific expiry date.
     *
     * <p>After {@code expiry} the browser will automatically discard the cookie.</p>
     *
     * @param name   the cookie name
     * @param value  the cookie value
     * @param expiry the date/time when the cookie should expire
     */
    public static void addCookieWithExpiry(String name, String value, Date expiry) {
        // Cookie constructor: (name, value, path, expiry)
        Cookie cookie = new Cookie(name, value, "/", expiry);
        log.debug("Adding expiring cookie: {}={} expires={}", name, value, expiry);
        manage().addCookie(cookie);
    }

    /**
     * Creates and adds a fully specified cookie.
     *
     * @param name     cookie name
     * @param value    cookie value
     * @param domain   the domain this cookie is valid for (e.g. {@code ".example.com"})
     * @param path     the URL path scope (e.g. {@code "/"})
     * @param expiry   expiry date, or {@code null} for a session cookie
     * @param isSecure {@code true} to restrict to HTTPS connections
     */
    public static void addCookie(String name, String value,
                                  String domain, String path,
                                  Date expiry, boolean isSecure) {
        Cookie cookie = new Cookie(name, value, domain, path, expiry, isSecure);
        log.debug("Adding full cookie: name={} domain={} secure={}", name, domain, isSecure);
        manage().addCookie(cookie);
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    /**
     * Returns the cookie with the given name, or {@code null} if it does not exist.
     *
     * <p>Returns {@code null} rather than throwing because tests often need to
     * <em>assert absence</em> of a cookie after logout.</p>
     *
     * @param name the cookie name
     * @return the {@link Cookie}, or {@code null}
     */
    public static Cookie getCookie(String name) {
        Cookie cookie = manage().getCookieNamed(name);
        log.debug("getCookie({}) → {}", name, cookie != null ? cookie.getValue() : "null");
        return cookie;
    }

    /**
     * Returns the cookie value for the given name, wrapped in an {@link Optional}.
     *
     * <p>Use this when you want to chain with {@code orElse()} / {@code orElseThrow()}.</p>
     *
     * @param name the cookie name
     * @return an {@link Optional} containing the value string, or empty if absent
     */
    public static Optional<String> getCookieValue(String name) {
        Cookie cookie = manage().getCookieNamed(name);
        return Optional.ofNullable(cookie).map(Cookie::getValue);
    }

    /**
     * Returns all cookies currently set for the active domain.
     *
     * @return an unmodifiable {@link Set} of {@link Cookie} objects
     */
    public static Set<Cookie> getAllCookies() {
        Set<Cookie> cookies = manage().getCookies();
        log.debug("getAllCookies() → {} cookies", cookies.size());
        return cookies;
    }

    /**
     * Returns {@code true} if a cookie with the given name exists.
     *
     * @param name the cookie name to check
     * @return {@code true} if the cookie exists
     */
    public static boolean cookieExists(String name) {
        return manage().getCookieNamed(name) != null;
    }

    /**
     * Returns the number of cookies currently set for the active domain.
     *
     * @return cookie count
     */
    public static int getCookieCount() {
        return manage().getCookies().size();
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    /**
     * Deletes the cookie with the given name.
     *
     * <p>Has no effect if no such cookie exists.</p>
     *
     * @param name the cookie name to delete
     */
    public static void deleteCookie(String name) {
        log.debug("Deleting cookie: {}", name);
        manage().deleteCookieNamed(name);
    }

    /**
     * Deletes a specific {@link Cookie} object.
     *
     * <p>Matches by name — the value, domain, and path of the provided cookie
     * object must match the stored cookie for deletion to succeed in some browsers.</p>
     *
     * @param cookie the {@link Cookie} to delete
     */
    public static void deleteCookie(Cookie cookie) {
        log.debug("Deleting cookie object: {}", cookie.getName());
        manage().deleteCookie(cookie);
    }

    /**
     * Deletes <em>all</em> cookies for the current domain.
     *
     * <p>Useful for resetting browser state between scenarios without restarting
     * the browser (faster than calling {@code driver.quit()} + re-launch).</p>
     */
    public static void deleteAllCookies() {
        log.debug("Deleting all cookies");
        manage().deleteAllCookies();
    }

    // ── Modify ────────────────────────────────────────────────────────────────

    /**
     * Updates the value of an existing cookie by deleting and re-adding it.
     *
     * <p>The WebDriver API provides no direct "update" method — the standard
     * approach is delete + add.</p>
     *
     * @param name     the name of the cookie to update
     * @param newValue the new value to set
     */
    public static void updateCookieValue(String name, String newValue) {
        Cookie existing = getCookie(name);
        if (existing == null) {
            log.warn("Cannot update cookie '{}' — it does not exist", name);
            return;
        }
        // Rebuild with same metadata but new value
        Cookie updated = new Cookie.Builder(name, newValue)
                .domain(existing.getDomain())
                .path(existing.getPath())
                .expiresOn(existing.getExpiry())
                .isSecure(existing.isSecure())
                .isHttpOnly(existing.isHttpOnly())
                .build();
        manage().deleteCookieNamed(name);
        manage().addCookie(updated);
        log.debug("Updated cookie: {}={}", name, newValue);
    }
}
