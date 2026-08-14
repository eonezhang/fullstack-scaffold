@organization @auth
Feature: Organization lifecycle
  As a CMS operator
  I want organization applications to be submitted and reviewed
  So that approved organizations can manage CMS access

  @smoke @application
  Scenario: Submit an organization application
    Given I am logged in as the default user
    When I submit a unique organization application
    Then the response status should be 201
    And the response should include a field named "id"
    And the response field "status" should equal "PENDING_APPROVAL"

  @approval
  Scenario: A system administrator approves an organization application
    Given I am logged in as the default user
    And I submitted a unique organization application
    When I approve the current organization as a system administrator
    Then the response status should be 202
    And the current organization should eventually be approved

  @rejection
  Scenario: A system administrator rejects an organization application
    Given I am logged in as the default user
    And I submitted a unique organization application
    When I reject the current organization as a system administrator
    Then the response status should be 200
    And the response field "status" should equal "REJECTED"
