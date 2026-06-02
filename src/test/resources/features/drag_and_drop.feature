@dragAndDrop @smoke
Feature: Drag and Drop Controls
  As a web user I want to perform drag and drop interactions

  @dragAtoB
  Scenario: Drag column A to column B position
    Given the user is on the drag and drop page
    When  the user drags column A to column B
    Then  column A should be labelled "B"
    And   column B should be labelled "A"

  @dragBtoA
  Scenario: Drag column B back to column A position
    Given the user is on the drag and drop page
    When  the user drags column A to column B
    And   the user drags column B to column A
    Then  column A should be labelled "A"

  @demoQADrop
  Scenario: Drag item to drop zone on DemoQA
    Given the user is on the DemoQA droppable page
    When  the user drags the item to the drop zone
    Then  the drop zone should show "Dropped"
