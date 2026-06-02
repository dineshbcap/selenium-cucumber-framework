@keyboard @smoke
Feature: Keyboard Action Controls
  As a web user I want to interact with pages using keyboard keys

  @enterKey
  Scenario: Press the Enter key
    Given the user is on the key presses page
    When  the user presses the Enter key
    Then  the key press result should contain "RETURN"

  @tabKey
  Scenario: Press the Tab key
    Given the user is on the key presses page
    When  the user presses the Tab key
    Then  the key press result should contain "TAB"

  @arrowKeys
  Scenario Outline: Press arrow keys
    Given the user is on the key presses page
    When  the user presses the <direction> key
    Then  the key press result should contain "<expected>"
    Examples:
      | direction   | expected |
      | Arrow Up    | UP       |
      | Arrow Down  | DOWN     |
      | Arrow Left  | LEFT     |
      | Arrow Right | RIGHT    |

  @escapeKey
  Scenario: Press the Escape key
    Given the user is on the key presses page
    When  the user presses the Escape key
    Then  the key press result should contain "ESCAPE"
