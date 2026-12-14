@users @post
Feature: Create a user
  As a QA engineer
  I want to create users through the ReqRes API
  So that I can verify the response confirms the new user

  Background:
    Given the ReqRes API is available

  @smoke
  Scenario: Create a user with valid data
    Given I have a user payload with name "morpheus" and job "leader"
    When I send a POST request to "/users"
    Then the response status code should be 201
    And the response field "name" should be "morpheus"
    And the response field "job" should be "leader"
    And the response should contain a generated "id"
    And the response should contain a generated "createdAt"
    And the response should match the schema "create-user-schema.json"

  Scenario Outline: Create users with different data
    Given I have a user payload with name "<name>" and job "<job>"
    When I send a POST request to "/users"
    Then the response status code should be 201
    And the response field "name" should be "<name>"
    And the response field "job" should be "<job>"

    Examples:
      | name    | job      |
      | neo     | the one  |
      | trinity | hacker   |
      | tank    | operator |