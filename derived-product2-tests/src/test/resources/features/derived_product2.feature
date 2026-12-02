@dp2 @footer
Feature: Bulls footer links

  Scenario: Export footer hyperlinks and find duplicates
    Given the DP2 home page is open
    When I scroll to the footer and collect its links
    Then I write a CSV report and identify duplicate hyperlinks
