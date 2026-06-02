@windowTab @smoke
Feature: Window and Tab Controls
  As a web user I want to handle multiple browser windows and tabs

  @openWindow
  Scenario: Open a new window and switch to it
    Given the user is on the windows page
    When  the user opens a new window
    Then  there should be 2 open windows
    When  the user switches to the new window
    Then  the new window heading should be "New Window"

  @closeWindow
  Scenario: Close a new window and return to the original
    Given the user is on the windows page
    When  the user opens a new window
    And   the user switches to the new window
    And   the user closes the new window and switches back
    Then  there should be 1 open windows
