@fileUpload @smoke
Feature: File Upload Controls
  As a web user I want to upload files

  @upload
  Scenario: Upload a text file
    Given the user is on the file upload page
    When  the user uploads a temp file named "test-upload" with content "Selenium test file"
    Then  the file upload should be successful
    And   the uploaded file name should contain "test-upload"

  @uploadCustomContent
  Scenario Outline: Upload files with various content
    Given the user is on the file upload page
    When  the user uploads a temp file named "<name>" with content "<content>"
    Then  the file upload should be successful
    Examples:
      | name        | content              |
      | report      | Test report data     |
      | log-file    | Log entry 1\nLine 2  |
