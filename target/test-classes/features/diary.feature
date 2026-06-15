@ui @smoke @regression
Feature: Dreams diary quality
  As a QA engineer
  I want diary data to be complete and valid
  So that analytics remain trustworthy

  Scenario: Diary row count and data quality
    Given the user opens the Dreams Diary page
    Then the diary contains exactly 10 entries
    And all dream types are either Good or Bad
    And each diary row is complete

  Scenario: Diary recurring dreams
    Given the user opens the Dreams Diary page
    Then recurring dreams include "Flying over mountains" and "Lost in maze"
