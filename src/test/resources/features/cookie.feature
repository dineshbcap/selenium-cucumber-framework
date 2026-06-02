@cookie @smoke
Feature: Browser Cookie Management
  As a QA engineer I want to manage browser cookies via Selenium
  to test session handling, login bypass, and cookie-based state.

  # ─── Cookie basics ───────────────────────────────────────────────────────────
  # Selenium exposes driver.manage().addCookie() / getCookies() / deleteCookie()
  # Cookies are scoped to the current domain — navigate first, then operate.

  @addCookie
  Scenario: Add a simple session cookie and verify it exists
    Given the user navigates to the base URL for cookie operations
    When  the user adds a cookie with name "testSession" and value "abc123"
    Then  the cookie named "testSession" should exist
    And   the cookie named "testSession" should have value "abc123"

  @readCookies
  Scenario: Read all cookies for the current domain
    Given the user navigates to the base URL for cookie operations
    Then  the page should have at least 0 cookies

  @deleteCookie
  Scenario: Delete a specific cookie by name
    Given the user navigates to the base URL for cookie operations
    When  the user adds a cookie with name "tempCookie" and value "temp"
    Then  the cookie named "tempCookie" should exist
    When  the user deletes the cookie named "tempCookie"
    Then  the cookie named "tempCookie" should not exist

  @deleteAllCookies
  Scenario: Clear all cookies for the current domain
    Given the user navigates to the base URL for cookie operations
    When  the user adds a cookie with name "cookie1" and value "v1"
    And   the user adds a cookie with name "cookie2" and value "v2"
    When  the user deletes all cookies
    Then  the cookie named "cookie1" should not exist
    And   the cookie named "cookie2" should not exist

  @updateCookie
  Scenario: Update the value of an existing cookie
    Given the user navigates to the base URL for cookie operations
    When  the user adds a cookie with name "prefs" and value "dark-mode"
    When  the user updates cookie "prefs" to value "light-mode"
    Then  the cookie named "prefs" should have value "light-mode"

  @cookieCount
  Scenario: Verify cookie count after adding cookies
    Given the user navigates to the base URL for cookie operations
    When  the user deletes all cookies
    And   the user adds a cookie with name "c1" and value "1"
    And   the user adds a cookie with name "c2" and value "2"
    And   the user adds a cookie with name "c3" and value "3"
    Then  the cookie count should be 3
