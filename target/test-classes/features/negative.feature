@negative
Feature: Unsuccessful API requests
  As a QA engineer
  I want to verify the API handles invalid requests properly
  So that clients receive clear error responses

  Background:
    Given the ReqRes API is available

  Scenario: Request a user that does not exist
    When I send a GET request to "/users/23"
    Then the response status code should be 404

  Scenario: Request an invalid endpoint
    When I send a GET request to "/invalid-endpoint"
    Then the response status code should be 200
    And the response list "data" should not be empty

  Scenario: Login without a password
    Given I have login credentials with email "eve.holt@reqres.in" and no password
    When I send a POST request to "/login"
    Then the response status code should be 400
    And the response field "error" should be "Missing password"
    And the response should match the schema "error-schema.json"

  Scenario: Register without a password
    Given I have login credentials with email "sydney@fife" and no password
    When I send a POST request to "/register"
    Then the response status code should be 400
    And the response field "error" should be "Missing password"

  Scenario Outline: Login with invalid credentials
    Given I have login credentials with email "<email>" and password "<password>"
    When I send a POST request to "/login"
    Then the response status code should be 400
    And the response field "error" should not be empty

    Examples:
      | email               | password |
      | nobody@nowhere.test | secret   |
      | not-an-email        | secret   |

  # VERIFY: Run ApiExplorer, then confirm the actual status codes.
  @verify
  Scenario: Request a user with an invalid id format
    When I send a GET request to "/users/abc"
    Then the response status code should be a client error

  @verify
  Scenario: Login with a missing request body
    When I send a POST request to "/login" with no body
    Then the response status code should be 400
