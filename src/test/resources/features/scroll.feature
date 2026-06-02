@scroll @smoke
Feature: Scroll Controls
  As a web user I want to scroll through page content

  @scrollDown
  Scenario: Scroll to the bottom of a large page
    Given the user is on the large page
    When  the user scrolls to the bottom of the page
    Then  the page should have scrolled

  @scrollByPixels
  Scenario: Scroll down by a specific number of pixels
    Given the user is on the large page
    When  the user scrolls down by 500 pixels
    Then  the page scroll position should be greater than 400

  @scrollBackToTop
  Scenario: Scroll to top after scrolling down
    Given the user is on the large page
    When  the user scrolls to the bottom of the page
    And   the user scrolls to the top of the page
    Then  the page scroll position should be greater than -1
