@hover @smoke
Feature: Hover / Tooltip Controls
  As a web user I want to see content revealed on mouse hover

  @hoverCount
  Scenario: Verify number of hoverable elements
    Given the user is on the hovers page
    Then  the page should have 3 avatar figures

  @hoverFirst
  Scenario: Hover over the first avatar reveals caption
    Given the user is on the hovers page
    When  the user hovers over the first avatar
    Then  the hover caption for avatar 1 should be visible
    And   the hover caption for avatar 1 should contain "user"

  @hoverEach
  Scenario Outline: Hover over each avatar
    Given the user is on the hovers page
    When  the user hovers over avatar <index>
    Then  the hover caption for avatar <index> should be visible
    Examples:
      | index |
      | 1     |
      | 2     |
      | 3     |
