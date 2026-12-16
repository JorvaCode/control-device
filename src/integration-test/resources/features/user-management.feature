@user
Feature: User management

  Scenario: List users without a token
    When I request the user list without a token
    Then the response status should be 401

  Scenario: List users with a valid token
    Given a user is registered with username "listusr" and password "secret123"
    When I log in with username "listusr" and password "secret123"
    Then the response status should be 200
    And the response should contain a bearer token
    When I request the user list with a valid token
    Then the response status should be 200
    And the response should contain a user with username "listusr"

  Scenario: List users with an invalid token
    When I request the user list with an invalid token
    Then the response status should be 401
