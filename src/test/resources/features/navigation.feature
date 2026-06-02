@navigation @smoke
Feature: Browser Navigation and Window Management
  As a QA engineer I want to test browser navigation controls and
  window management to verify URL routing, history, and viewport sizing.

  # ─── URL navigation ───────────────────────────────────────────────────────────
  # driver.get(url) and driver.navigate().to(url) load a page.
  # navigate().to() also pushes the URL onto the browser history stack.

  @urlNavigation
  Scenario: Navigate to a URL and verify the page title
    When  the user navigates to the home page
    Then  the page title should contain "The Internet"
    And   the current URL should contain "the-internet"

  # ─── Browser history ──────────────────────────────────────────────────────────
  # navigate().back() and navigate().forward() traverse browser history.

  @historyNavigation
  Scenario: Navigate forward and back through browser history
    When  the user navigates to the home page
    And   the user navigates to the checkboxes page
    Then  the current URL should contain "checkboxes"
    When  the user navigates back
    Then  the current URL should contain "the-internet"
    When  the user navigates forward
    Then  the current URL should contain "checkboxes"

  @refresh
  Scenario: Refresh the current page
    When  the user navigates to the home page
    Then  the page title should contain "The Internet"
    When  the user refreshes the page
    Then  the page title should contain "The Internet"

  # ─── Window management ───────────────────────────────────────────────────────
  # driver.manage().window() provides maximize, minimize, fullscreen, size, position.

  @maximize
  Scenario: Maximize the browser window
    When  the user navigates to the home page
    And   the user maximizes the browser window
    Then  the window width should be greater than 800

  @setWindowSize
  Scenario: Resize the browser window to a specific size
    When  the user navigates to the home page
    And   the user sets the window size to 1024 by 768
    Then  the window width should be 1024
    And   the window height should be 768

  @mobileViewport
  Scenario: Switch to mobile viewport size
    When  the user navigates to the home page
    And   the user sets the window to mobile viewport
    Then  the window width should be less than 500

  @tabletViewport
  Scenario: Switch to tablet viewport size
    When  the user navigates to the home page
    And   the user sets the window to tablet viewport
    Then  the window width should be greater than 700

  # ─── Page readiness ──────────────────────────────────────────────────────────

  @pageLoaded
  Scenario: Verify the page has fully loaded
    When  the user navigates to the home page
    Then  the page should be fully loaded
