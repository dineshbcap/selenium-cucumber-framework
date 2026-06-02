@browserStorage @smoke
Feature: Browser Web Storage (localStorage and sessionStorage)
  As a QA engineer I want to interact with browser Web Storage
  to test client-side state, caching, and preference persistence.

  # ─── localStorage ────────────────────────────────────────────────────────────
  # localStorage persists across page reloads and browser restarts.
  # Scoped to the current origin (protocol + domain + port).
  # Selenium access: JavascriptExecutor.executeScript("localStorage.setItem('k','v')")

  @localStorageSet
  Scenario: Set and read a value in localStorage
    Given the user navigates to the base URL for storage operations
    When  the user sets localStorage key "theme" to value "dark"
    Then  the localStorage key "theme" should have value "dark"

  @localStorageRemove
  Scenario: Remove a key from localStorage
    Given the user navigates to the base URL for storage operations
    When  the user sets localStorage key "tempKey" to value "tempVal"
    Then  the localStorage key "tempKey" should exist
    When  the user removes localStorage key "tempKey"
    Then  the localStorage key "tempKey" should not exist

  @localStorageClear
  Scenario: Clear all localStorage entries
    Given the user navigates to the base URL for storage operations
    When  the user sets localStorage key "key1" to value "val1"
    And   the user sets localStorage key "key2" to value "val2"
    When  the user clears all localStorage entries
    Then  the localStorage key "key1" should not exist
    And   the localStorage key "key2" should not exist

  @localStorageMultiple
  Scenario Outline: Store multiple key-value pairs in localStorage
    Given the user navigates to the base URL for storage operations
    When  the user sets localStorage key "<key>" to value "<value>"
    Then  the localStorage key "<key>" should have value "<value>"
    Examples:
      | key          | value        |
      | username     | john_doe     |
      | language     | en-US        |
      | cart-count   | 3            |

  # ─── sessionStorage ──────────────────────────────────────────────────────────
  # sessionStorage is tab-scoped — cleared when the tab is closed.
  # Useful for one-session data like wizard step state.

  @sessionStorageSet
  Scenario: Set and read a value in sessionStorage
    Given the user navigates to the base URL for storage operations
    When  the user sets sessionStorage key "step" to value "2"
    Then  the sessionStorage key "step" should have value "2"

  @sessionStorageRemove
  Scenario: Remove a key from sessionStorage
    Given the user navigates to the base URL for storage operations
    When  the user sets sessionStorage key "flow" to value "checkout"
    Then  the sessionStorage key "flow" should exist
    When  the user removes sessionStorage key "flow"
    Then  the sessionStorage key "flow" should not exist
