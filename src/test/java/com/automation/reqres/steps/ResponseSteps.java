package com.automation.reqres.steps;

import com.automation.reqres.context.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.But;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ResponseSteps {

    private final ScenarioContext ctx;

    public ResponseSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    private Response response() {
        Assert.assertNotNull(ctx.getResponse(), "No response yet: did a When step run?");
        return ctx.getResponse();
    }

    @Then("the response status code should be {int}")
    public void statusCodeShouldBe(int expected) {
        Assert.assertEquals(response().getStatusCode(), expected,
                "Unexpected status. Body: " + response().asString());
    }

    @Then("the response status code should be a client error")
    public void statusShouldBeClientError() {
        int status = response().getStatusCode();
        Assert.assertTrue(status >= 400 && status < 500,
                "Expected a 4xx status but got " + status + ". Body: " + response().asString());
    }

    @And("the response field {string} should be {int}")
    public void fieldShouldBeInt(String path, int expected) {
        Object actual = response().jsonPath().get(path);
        Assert.assertEquals(actual, (Object) expected, "Field " + path);
    }

    @And("the response field {string} should be {string}")
    public void fieldShouldBeString(String path, String expected) {
        Object actual = response().jsonPath().get(path);
        Assert.assertEquals(String.valueOf(actual), expected, "Field " + path);
    }

    @And("the response field {string} should not be empty")
    public void fieldShouldNotBeEmpty(String path) {
        Object actual = response().jsonPath().get(path);
        Assert.assertNotNull(actual, "Field " + path + " is missing");
        Assert.assertFalse(String.valueOf(actual).isBlank(), "Field " + path + " is blank");
    }

    @And("the response list {string} should not be empty")
    public void listShouldNotBeEmpty(String path) {
        List<?> list = response().jsonPath().getList(path);
        Assert.assertNotNull(list, "List " + path + " is missing");
        Assert.assertFalse(list.isEmpty(), "List " + path + " is empty");
    }

    @And("the response should contain a generated {string}")
    public void shouldContainGenerated(String field) {
        Assert.assertNotNull(response().jsonPath().get(field),
                "Expected a generated value for " + field);
    }

    @But("the response should not contain the field {string}")
    public void shouldNotContainField(String field) {
        Assert.assertNull(response().jsonPath().get(field),
                "Field " + field + " should be absent");
    }

    @And("the response should match the schema {string}")
    public void shouldMatchSchema(String schemaFile) {
        response().then().body(matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    @And("the response body should be empty")
    public void bodyShouldBeEmpty() {
        Assert.assertTrue(response().asString().isEmpty(),
                "Expected an empty body but got: " + response().asString());
    }

    @And("the response header {string} should contain {string}")
    public void headerShouldContain(String name, String expected) {
        String actual = response().getHeader(name);
        Assert.assertNotNull(actual, "Header " + name + " is missing");
        Assert.assertTrue(actual.toLowerCase().contains(expected.toLowerCase()),
                "Header " + name + " was '" + actual + "'");
    }

    @And("the response time should be less than {int} milliseconds")
    public void responseTimeShouldBeLessThan(int limitMs) {
        long actual = response().getTime();
        Assert.assertTrue(actual < limitMs, "Response took " + actual + " ms (limit " + limitMs + ")");
    }
}
