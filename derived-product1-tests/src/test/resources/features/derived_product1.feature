@dp1 @tickets
Feature: Sixers tickets carousel

  Scenario: Validate ticket carousel slides
    Given the DP1 home page is open
    When I count and inspect the tickets slides
    Then each slide title and duration match the expected test data
