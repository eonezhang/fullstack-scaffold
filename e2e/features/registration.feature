@registration
Feature: User registration
  As a prospective organization user
  I want to create a global account
  So that I can participate in CMS organization workflows

  @smoke
  Scenario: Register a new global organization user
    When I register a unique user
    Then the response status should be 201
    And the response should include a field named "id"
    And the response field "email" should equal the registered user email

  @validation
  Scenario: Registration requires valid user input
    When I submit an invalid registration request
    Then the response status should be 400
