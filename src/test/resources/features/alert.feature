@alert @smoke
Feature: Alert, Confirm, and Prompt Controls
  As a web user I want to interact with JavaScript dialogs

  @jsAlert @chrome
  Scenario: Accept a JavaScript alert
    Given the user is on the JavaScript alerts page
    When  the user triggers a JS alert and accepts it
    Then  the alert result should show "alert"

  @jsConfirmAccept @firefox
  Scenario: Accept a JavaScript confirm dialog
    Given the user is on the JavaScript alerts page
    When  the user triggers a JS confirm and accepts it
    Then  the alert result should show "Ok"

  @jsConfirmDismiss @safari
  Scenario: Dismiss a JavaScript confirm dialog
    Given the user is on the JavaScript alerts page
    When  the user triggers a JS confirm and dismisses it
    Then  the alert result should show "Cancel"

  @jsPrompt @chrome
  Scenario: Answer a JavaScript prompt
    Given the user is on the JavaScript alerts page
    When  the user answers the JS prompt with "Selenium Automation"
    Then  the alert result should show "Selenium Automation"
