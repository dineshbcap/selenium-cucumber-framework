@table @smoke
Feature: Table Controls
  As a web user I want to interact with data tables

  @display
  Scenario: Verify table is displayed with correct structure
    Given the user is on the tables page
    Then  the table should be displayed
    And   the table should have at least 4 rows
    And   the table should have 6 columns

  @cellValue
  Scenario: Read a specific cell value
    Given the user is on the tables page
    Then  the cell at row 0 and column 0 should contain "Smith"

  @search
  Scenario: Verify a specific row exists in the table
    Given the user is on the tables page
    Then  the table should contain a row with "jsmith@"

  @sortLastName
  Scenario: Sort table by last name
    Given the user is on the tables page
    When  the user sorts the table by last name
    Then  the first column values should be sorted alphabetically

  @sortEmail
  Scenario: Sort table by email
    Given the user is on the tables page
    When  the user sorts the table by email
    Then  the table should be displayed
