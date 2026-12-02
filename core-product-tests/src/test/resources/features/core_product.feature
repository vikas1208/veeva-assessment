@core
Feature: Core product automation

  @cp @jackets
  Scenario: Collect jackets from all Men's pages
    Given the CP home page is open
    When I navigate to Shop and Men's jackets
    Then I collect every jacket title price and top seller message to a text artifact

  @cp @videos
  Scenario: Count recent Warriors video feeds
    Given the CP home page is open
    When I open New and Features
    Then I count video feeds and those that are at least 3 days old
