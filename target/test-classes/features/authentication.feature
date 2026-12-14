@auth
Feature: Authentication
  As a QA engineer
  I want to verify login, registration and token handling
  So that authenticated flows work as documented

  Background:
    Given the ReqRes API is available

  @smoke
  Scenario: Successful login returns a token
    Given I have valid login credentials
    When I send a POST request to "/login"
    Then the response status code should be 200
    And the response should contain a generated "token"
    And the response should match the schema "login-success-schema.json"

  Scenario: Successful registration returns an id and a token
    Given I have login credentials with email "eve.holt@reqres.in" and password "pistol"
    When I send a POST request to "/register"
    Then the response status code should be 200
    And the response should contain a generated "id"
    And the response should contain a generated "token"

  # # ReqRes does not enforce bearer tokens on /users, so this checks the token
  # # is obtained and sent without breaking the request, not that it is validated.
  # Scenario: Request sent with a bearer token
  #   Given I am authenticated with a bearer token
  #   When I send a GET request to "/users/2"
  #   Then the response status code should be 200
  #   And the response field "data.id" should be 2

  # VERIFY: run ApiExplorer, then set the real status code and remove @verify
  @verify @negative
  Scenario: Request with an invalid API key is rejected
    Given I use an invalid API key
    When I send a GET request to "/users/2"
    Then the response status code should be a client error