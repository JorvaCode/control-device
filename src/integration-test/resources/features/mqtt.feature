@mqtt
Feature: MQTT publishing

  Scenario: Publish without a token
    When I publish message "ON" to topic "devices/led" without a token
    Then the response status should be 401
    And no MQTT message should be published

  Scenario: Publish with a valid token
    Given a user is registered with username "mqttusr" and password "secret123"
    When I log in with username "mqttusr" and password "secret123"
    Then the response status should be 200
    And the response should contain a bearer token
    When I publish message "ON" to topic "devices/led" with a valid token
    Then the response status should be 200
    And the response body should be "MQTT Message Sent"
    And the MQTT message "ON" should be published to topic "devices/led"

  Scenario: Publish while the MQTT broker is unavailable and after it recovers
    Given a user is registered with username "mqttrec" and password "secret123"
    And the MQTT broker is unavailable
    When I log in with username "mqttrec" and password "secret123"
    Then the response status should be 200
    And the response should contain a bearer token
    When I publish message "ON" to topic "devices/led" with a valid token
    Then the response status should be 503
    And the response body should be "MQTT broker unavailable, retry later"
    And no MQTT message should be published
    When the MQTT broker becomes available
    And I publish message "ON" to topic "devices/led" with a valid token
    Then the response status should be 200
    And the response body should be "MQTT Message Sent"
    And the MQTT message "ON" should be published to topic "devices/led"
