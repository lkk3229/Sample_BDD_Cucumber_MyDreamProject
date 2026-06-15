@ui @smoke @regression
Feature: Dream totals integrity
  As a reporting stakeholder
  I want summary numbers to be accurate
  So that dashboard decisions are reliable

  Scenario: Summary metrics are correct
    Given the user opens the Dreams Total page
    Then summary metrics are Good=6 Bad=4 Total=10 Recurring=2
    And good and bad dream totals add up to total dreams

  Scenario: Recurring count is consistent with diary
    Given the user opens the Dreams Total page
    Then the recurring total matches diary-derived recurring dreams
