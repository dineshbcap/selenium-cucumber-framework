@datePicker @smoke
Feature: Date Picker Controls
  As a web user I want to interact with date picker widgets

  @openCalendar
  Scenario: Open the calendar widget
    Given the user is on the date picker page
    When  the user opens the calendar
    Then  the calendar should be open

  @selectDate
  Scenario: Select a specific date via keyboard
    Given the user is on the date picker page
    When  the user selects the date "05/15/2025"
    Then  the selected date should be "05/15/2025"

  @selectMonth
  Scenario: Select a specific month in the calendar
    Given the user is on the date picker page
    When  the user selects month "June"
    And   the user selects year "2025"

  @parameterized
  Scenario Outline: Select various dates
    Given the user is on the date picker page
    When  the user selects the date "<date>"
    Then  the selected date should be "<date>"
    Examples:
      | date       |
      | 01/01/2025 |
      | 12/31/2025 |
      | 06/15/2026 |
