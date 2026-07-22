@invitation @auth
Feature: Organization invitations
  As an active organization administrator
  I want to invite users
  So that organization membership can be provisioned

  @smoke @invite
  Scenario: Organization administrator creates an invitation
    Given I am logged in as the default user
    And I know an active organization id
    When I invite a unique user as an organization administrator
    Then the response status should be 201
    And the response should include a field named "id"
    And the response field "email" should equal the invited user email

  @list
  Scenario: Organization administrator lists invitations
    Given I am logged in as the default user
    And I know an active organization id
    When I list invitations as an organization administrator
    Then the response status should be 200
    And the response body should be an array

  @acceptance
  Scenario: Invited user accepts an invitation token
    Given I am logged in as the default user
    And I know an invitation token
    When I accept the invitation with the authenticated session
    Then the response status should be 202
