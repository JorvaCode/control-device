@auth
Feature: Authentication

  Scenario: Register a new user
    Given no user is registered with username "newuser"
    When I register with username "newuser", email "newuser@example.com" and password "secret123"
    Then the response status should be 201
    And the response should contain a bearer token
    And the response user username should be "newuser"

  Scenario: Register with an existing username
    Given a user is registered with username "existing" and password "secret123"
    When I register with username "existing", email "other@example.com" and password "secret123"
    Then the response status should be 400

  Scenario: Register with an invalid email
    When I register with username "badmail", email "not-an-email" and password "secret123"
    Then the response status should be 400

  Scenario: Login with valid credentials
    Given a user is registered with username "loginusr" and password "secret123"
    When I log in with username "loginusr" and password "secret123"
    Then the response status should be 200
    And the response should contain a bearer token
    And the response user username should be "loginusr"

  Scenario: Login with an invalid password
    Given a user is registered with username "loginusr" and password "secret123"
    When I log in with username "loginusr" and password "wrongpass"
    Then the response status should be 401

  Scenario: Login with an unknown user
    Given no user is registered with username "ghost"
    When I log in with username "ghost" and password "secret123"
    Then the response status should be 401
