package com.automation.reqres.StepDefinition;


import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ReqResStepDefinitions {

    private RequestSpecification requestSpec;
    private Response response;
    private Map<String, Object> requestBody;

    // ---------------- GIVEN ----------------

    @Given("the ReqRes API is available")
    public void theReqResApiIsAvailable() {

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri("https://reqres.in")
                .setBasePath("/api")
                .setAccept(ContentType.JSON);

        String apiKey = System.getProperty(
                "reqres.key",
                System.getenv("REQRES_API_KEY")
        );

        if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException(
                        "REQRES_API_KEY environment variable is not set"
                );
        }
            builder.addHeader("x-api-key", apiKey);
            requestSpec = new RequestSpecBuilder()
            .setBaseUri("https://reqres.in")
            .setBasePath("/api")
            .addHeader("x-api-key", apiKey)
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .build();
        }

        


    @Given("I have a user payload with name {string} and job {string}")
    public void iHaveAUserPayloadWithNameAndJob(String name, String job) {

        requestBody = new LinkedHashMap<>();
        requestBody.put("name", name);
        requestBody.put("job", job);
    }

    @Given("I have a payload with only the job {string}")
    public void iHaveAPayloadWithOnlyTheJob(String job) {

        requestBody = new LinkedHashMap<>();
        requestBody.put("job", job);
    }

    @Given("I have login credentials with email {string} and no password")
    public void iHaveLoginCredentialsWithEmailAndNoPassword(String email) {

        requestBody = new LinkedHashMap<>();
        requestBody.put("email", email);
    }

    @Given("I have login credentials with email {string} and password {string}")
    public void iHaveLoginCredentialsWithEmailAndPassword(
            String email, String password) {

        requestBody = new LinkedHashMap<>();
        requestBody.put("email", email);
        requestBody.put("password", password);
    }

    @Given("I have valid login credentials")
    public void iHaveValidLoginCredentials() {

    requestBody = new HashMap<>();

    requestBody.put("email", "eve.holt@reqres.in");
    requestBody.put("password", "cityslicka");
}

   @Given("I am authenticated with a bearer token")
   public void iAmAuthenticatedWithABearerToken() {

    String token = System.getenv("REQRES_BEARER_TOKEN");

    if (token == null || token.isBlank()) {
        throw new IllegalStateException(
            "REQRES_BEARER_TOKEN environment variable is not set"
        );
    }

             requestSpec = new RequestSpecBuilder()
            .setBaseUri("https://reqres.in")
            .setBasePath("/api")
            .setAccept(ContentType.JSON)
            .addHeader("x-api-key", System.getenv("REQRES_API_KEY"))
            .addHeader("Authorization", "Bearer " + token)
            .build();
        }

        @Given("I use an invalid API key")
        public void iUseAnInvalidApiKey() {

        requestSpec = new RequestSpecBuilder()
            .setBaseUri("https://reqres.in")
            .setBasePath("/api")
            .setAccept(ContentType.JSON)
            .addHeader("x-api-key", "invalid-test-key")
            .build();
}

    // ---------------- WHEN ----------------

    @When("I send a GET request to {string}")
    public void iSendGetRequest(String endpoint) {

        response = given()
                .spec(requestSpec)
                .when()
                .get(endpoint);
    }

    @When("I send a POST request to {string}")
    public void iSendPostRequest(String endpoint) {

        response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post(endpoint);
    }

    @When("I send a POST request to {string} with no body")
    public void iSendPostRequestWithNoBody(String endpoint) {

        response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .when()
                .post(endpoint);
    }

    @When("I send a PUT request to {string}")
    public void iSendPutRequest(String endpoint) {

        response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .put(endpoint);
    }

    @When("I send a PATCH request to {string}")
    public void iSendPatchRequest(String endpoint) {

        response = given()
                .spec(requestSpec)
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .patch(endpoint);
    }

    @When("I send a DELETE request to {string}")
    public void iSendDeleteRequest(String endpoint) {

        response = given()
                .spec(requestSpec)
                .when()
                .delete(endpoint);
    }

    // ---------------- THEN ----------------

    @Then("the response time should be less than {int} milliseconds")
    public void theResponseTimeShouldBeLessThan(Integer maxTime) {

    long actualTime = response.getTime();

    Assert.assertTrue(
        actualTime < maxTime,
        "Expected response time below " + maxTime +
        " ms, but was " + actualTime + " ms"
    );
}

    

    @Then("the response header {string} should contain {string}")
public void theResponseHeaderShouldContain(
        String headerName, String expectedValue) {

    String actualValue = response.getHeader(headerName);

    Assert.assertTrue(
        actualValue != null && actualValue.contains(expectedValue),
        "Expected header " + headerName +
        " to contain " + expectedValue +
        " but found: " + actualValue
    );
}

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(Integer expectedStatusCode) {

        Assert.assertNotNull(response, "No API response was received.");

        Assert.assertEquals(
                response.getStatusCode(),
                expectedStatusCode.intValue(),
                "Unexpected HTTP status code. Response body: "
                        + response.asString()
        );
    }

    @Then("the response field {string} should be {string}")
    public void theResponseFieldShouldBeString(
            String field, String expectedValue) {

        Object actualValue = response.jsonPath().get(field);

        Assert.assertNotNull(
                actualValue,
                "Response field '" + field + "' was not found."
        );

        Assert.assertEquals(
                String.valueOf(actualValue),
                expectedValue,
                "Unexpected value for response field: " + field
        );
    }

    @Then("the response field {string} should be {int}")
    public void theResponseFieldShouldBeInteger(
            String field, Integer expectedValue) {

        Object actualValue = response.jsonPath().get(field);

        Assert.assertNotNull(
                actualValue,
                "Response field '" + field + "' was not found."
        );

        Assert.assertTrue(
                actualValue instanceof Number,
                "Response field '" + field + "' is not numeric."
        );

        Assert.assertEquals(
                ((Number) actualValue).intValue(),
                expectedValue.intValue(),
                "Unexpected numeric value for field: " + field
        );
    }

    @Then("the response field {string} should not be empty")
    public void theResponseFieldShouldNotBeEmpty(String field) {

        Object actualValue = response.jsonPath().get(field);

        Assert.assertNotNull(
                actualValue,
                "Response field '" + field + "' is missing."
        );

        Assert.assertFalse(
                String.valueOf(actualValue).isBlank(),
                "Response field '" + field + "' is empty."
        );
    }

    @Then("the response should contain a generated {string}")
    public void theResponseShouldContainGeneratedField(String field) {

        Object actualValue = response.jsonPath().get(field);

        Assert.assertNotNull(
                actualValue,
                "Generated field '" + field + "' is missing."
        );

        Assert.assertFalse(
                String.valueOf(actualValue).isBlank(),
                "Generated field '" + field + "' is empty."
        );
    }

    @Then("the response list {string} should not be empty")
    public void theResponseListShouldNotBeEmpty(String field) {

        List<?> values = response.jsonPath().getList(field);

        Assert.assertNotNull(
                values,
                "Response list '" + field + "' was not found."
        );

        Assert.assertFalse(
                values.isEmpty(),
                "Response list '" + field + "' is empty."
        );
    }

    @Then("the response body should be empty")
    public void theResponseBodyShouldBeEmpty() {

        Assert.assertTrue(
                response.asString().trim().isEmpty(),
                "Expected an empty response body but received: "
                        + response.asString()
        );
    }

    @Then("the response should not contain the field {string}")
    public void theResponseShouldNotContainField(String field) {

        Map<String, Object> responseMap =
                response.jsonPath().getMap("$");

        Assert.assertFalse(
                responseMap.containsKey(field),
                "Response unexpectedly contains field: " + field
        );
    }

    @Then("the response should match the schema {string}")
    public void theResponseShouldMatchSchema(String schemaFile) {

        response.then()
                .assertThat()
                .body(
                        matchesJsonSchemaInClasspath(
                                "schemas/" + schemaFile
                        )
                );
    }

    @Then("the response status code should be a client error")
    public void theResponseStatusCodeShouldBeAClientError() {

    int actualStatusCode = response.getStatusCode();

    Assert.assertTrue(
            actualStatusCode >= 400 && actualStatusCode < 500,
            "Expected a 4xx client error, but received: " + actualStatusCode
    );
}
}

