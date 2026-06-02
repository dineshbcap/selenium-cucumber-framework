@iframe @smoke
Feature: IFrame Controls
  As a web user I want to interact with content inside iframes

  @switchIn
  Scenario: Switch into an iframe and read content
    Given the user is on the iframe page
    Then  the iframe should be present on the page
    Then  the iframe body should contain "Your content goes here"

  @typeInIframe
  Scenario: Type text inside an iframe
    Given the user is on the iframe page
    When  the user types "Hello from Selenium" inside the iframe
    Then  the iframe body should contain "Hello from Selenium"

  @nestedMiddle
  Scenario: Read content from a nested middle frame
    Given the user is on the nested frames page
    Then  the middle frame should contain "MIDDLE"

  @nestedBottom
  Scenario: Read content from the bottom frame
    Given the user is on the nested frames page
    Then  the bottom frame should contain "BOTTOM"
