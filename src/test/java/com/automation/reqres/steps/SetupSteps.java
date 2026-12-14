package com.automation.reqres.steps;


import com.automation.reqres.api.ReqResClient;
import com.automation.reqres.config.ConfigReader;
import com.automation.reqres.context.ScenarioContext;
import com.automation.reqres.models.UserPayload;
import io.cucumber.java.en.Given;

public class SetupSteps {

    private final ScenarioContext ctx;

    public SetupSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("the ReqRes API is available")
    public void theApiIsAvailable() {
        // No request here (it would use up rate limit). Base URI and key are applied by ReqResClient.
        ctx.setBody(null);
    }

    @Given("I have a user payload with name {string} and job {string}")
    public void userPayload(String name, String job) {
        ctx.setBody(new UserPayload(name, job));
    }

    @Given("I have a payload with only the job {string}")
    public void jobOnlyPayload(String job) {
        ctx.setBody(new UserPayload(null, job));
    }

    @Given("I have valid login credentials")
    public void validCredentials() {
        ctx.setBody(ReqResClient.credentials(
                ConfigReader.get("login.email"), ConfigReader.get("login.password")));
    }

    @Given("I have login credentials with email {string} and no password")
    public void credentialsWithoutPassword(String email) {
        ctx.setBody(ReqResClient.credentials(email, null));
    }

    @Given("I have login credentials with email {string} and password {string}")
    public void credentials(String email, String password) {
        ctx.setBody(ReqResClient.credentials(email, password));
    }

    @Given("I set the request header {string} to {string}")
    public void setHeader(String name, String value) {
        ctx.getHeaders().put(name, value);
    }

    @Given("I use an invalid API key")
    public void invalidApiKey() {
        ctx.getHeaders().put("x-api-key", "invalid_key_for_testing");
    }

    @Given("I am authenticated with a bearer token")
    public void bearerToken() {
        ctx.getHeaders().put("Authorization", "Bearer " + ReqResClient.bearerToken());
    }
}
