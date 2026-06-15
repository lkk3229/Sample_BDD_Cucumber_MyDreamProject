@ai @regression
Feature: AI dream classification
  As a quality team
  I want AI categorization to stay aligned with portal expectations
  So that AI-assisted tagging remains reliable

  @ui
  Scenario: AI classification aligns with all diary dreams
    Given AI validation is enabled
    When AI validates all unique diary dreams against table categories
    Then all AI diary validations pass

  Scenario: AI classifies Monster chase as bad
    Given AI validation is enabled
    When AI classifies the dream "Monster chase"
    Then the AI result is "BAD"

  Scenario: AI classification aligns with Excel seed data
    Given AI validation is enabled
    When AI validates all dreams from Excel seed data
    Then all Excel AI validations pass
