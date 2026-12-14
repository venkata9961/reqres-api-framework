@users @put @patch
Feature: Update user details
  As a QA engineer
  I want to update users through the ReqRes API
  So that I can verify full and partial updates are reflected in the response

  Background:
    Given the ReqRes API is available

  @smoke
  Scenario: Replace a user with PUT
    Given I have a user payload with name "morpheus" and job "zion resident"
    When I send a PUT request to "/users/2"
    Then the response status code should be 200
    And the response field "name" should be "morpheus"
    And the response field "job" should be "zion resident"
    And the response should contain a generated "updatedAt"
    And the response should match the schema "update-user-schema.json"

  Scenario: Partially update a user with PATCH
    Given I have a payload with only the job "tester"
    When I send a PATCH request to "/users/2"
    Then the response status code should be 200
    And the response field "job" should be "tester"
    And the response should contain a generated "updatedAt"
    But the response should not contain the field "name"