@radioButton @smoke
Feature: Radio Button Controls
  As a web user I want to interact with radio buttons

  @selectYes
  Scenario: Select the Yes radio button
    Given the user is on the radio button page
    When  the user selects the "Yes" radio button
    Then  the "Yes" radio button should be selected
    And   the radio success message should contain "Yes"

  @selectImpressive
  Scenario: Select the Impressive radio button
    Given the user is on the radio button page
    When  the user selects the "Impressive" radio button
    Then  the "Impressive" radio button should be selected
    And   the radio success message should contain "Impressive"

  @disabled
  Scenario: Verify No radio button is disabled
    Given the user is on the radio button page
    Then  the No radio button should be disabled

  @mutualExclusion
  Scenario: Selecting one radio deselects the other
    Given the user is on the radio button page
    When  the user selects the "Yes" radio button
    And   the user selects the "Impressive" radio button
    Then  the "Impressive" radio button should be selected
    And   the radio success message should contain "Impressive"
