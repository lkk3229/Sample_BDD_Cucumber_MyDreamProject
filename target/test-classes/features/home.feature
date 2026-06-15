@ui @smoke @regression
Feature: Home page behavior
  As a user of Dream Portal
  I want the home page to load and route correctly
  So that I can navigate to diary and totals

  Scenario: Loading sequence and main controls are visible
    Given the user opens the Dream Portal home page
    Then the loading animation is displayed initially
    When the user waits for the loading animation to disappear
    Then the main content and My Dreams button are visible
    And the home page stats include 10 dreams and 7 days

  Scenario: My Dreams opens diary and total in new tabs
    Given the user opens the Dream Portal home page
    When the user waits for the loading animation to disappear
    And the user clicks the My Dreams button
    Then two new tabs open for diary and total pages
