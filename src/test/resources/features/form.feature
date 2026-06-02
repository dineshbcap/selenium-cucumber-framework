@form @smoke
Feature: Form Controls
  As a web user I want to fill and submit complete HTML forms

  @submitForm
  Scenario: Fill and submit a practice form
    Given the user is on the practice form page
    When  the user fills and submits the form with first "John" last "Doe" email "john@example.com" gender "Male" mobile "0123456789"
    Then  the form submission modal should be displayed
    And   the modal title should be "Thanks for submitting the form"
    And   the submitted "Student Name" should be "John Doe"

  @femaleGender
  Scenario: Submit form with female gender
    Given the user is on the practice form page
    When  the user fills and submits the form with first "Jane" last "Smith" email "jane@example.com" gender "Female" mobile "9876543210"
    Then  the form submission modal should be displayed

  @parameterized
  Scenario Outline: Submit form with different names
    Given the user is on the practice form page
    When  the user fills and submits the form with first "<first>" last "<last>" email "<email>" gender "Male" mobile "0123456789"
    Then  the form submission modal should be displayed
    Examples:
      | first | last    | email              |
      | Alice | Tester  | alice@test.com     |
      | Bob   | Builder | bob@example.com    |
