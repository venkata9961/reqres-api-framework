@users @get
Feature: Retrieve users
  As a QA engineer
  I want to read user data from the ReqRes API
  So that I can verify the user endpoints return correct information

  Background:
    Given the ReqRes API is available

  @smoke
  Scenario: Retrieve a list of users
    When I send a GET request to "/users?page=2"
    Then the response status code should be 200
    And the response field "page" should be 2
    And the response field "per_page" should be 6
    And the response list "data" should not be empty
    And the response should match the schema "users-list-schema.json"

  @smoke
  Scenario: Retrieve a single user
    When I send a GET request to "/users/2"
    Then the response status code should be 200
    And the response field "data.id" should be 2
    And the response should match the schema "user-schema.json"

  Scenario Outline: Verify user details
    When I send a GET request to "/users/<id>"
    Then the response status code should be 200
    And the response field "data.first_name" should be "<first_name>"
    And the response field "data.email" should be "<email>"

    Examples:
      | id | first_name | email                      |
      | 2  | Janet      | janet.weaver@reqres.in     |
      | 7  | Michael    | michael.lawson@reqres.in   |
      | 8  | Lindsay    | lindsay.ferguson@reqres.in |

  Scenario: Verify response headers
    When I send a GET request to "/users/2"
    Then the response status code should be 200
    And the response header "Content-Type" should contain "application/json"

  Scenario: Verify response time
    When I send a GET request to "/users/2"
    Then the response status code should be 200
    And the response time should be less than 5000 milliseconds