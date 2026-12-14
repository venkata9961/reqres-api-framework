package com.automation.reqres.steps;


import com.automation.reqres.api.ReqResClient;
import com.automation.reqres.context.ScenarioContext;
import io.cucumber.java.en.When;

public class RequestSteps {

    private final ScenarioContext ctx;

    public RequestSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I send a {word} request to {string}")
    public void sendRequest(String method, String path) {
        execute(method, path, ctx.getBody());
    }

    @When("I send a {word} request to {string} with no body")
    public void sendRequestWithNoBody(String method, String path) {
        ctx.setBody(null);
        execute(method, path, null);
    }

    private void execute(String method, String path, Object body) {
        ctx.setRequestSummary(method.toUpperCase() + " " + path
                + "\nHeaders set by test: " + ctx.getHeaders().keySet()
                + "\nBody: " + (body == null ? "(none)" : body));
        ctx.setResponse(ReqResClient.send(method, path, body, ctx.getHeaders()));
    }
}
