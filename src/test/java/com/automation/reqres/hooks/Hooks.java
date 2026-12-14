package com.automation.reqres.hooks;

import com.automation.reqres.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        System.out.println("\n>>> Scenario: " + scenario.getName());
    }

    @Before(value = "@negative", order = 1)
    public void beforeNegative() {
        System.out.println("    (negative test: an error response is expected)");
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach(ctx.getRequestSummary(), "text/plain", "Request");
            if (ctx.getResponse() != null) {
                scenario.attach("Status: " + ctx.getResponse().getStatusCode()
                                + "\nTime: " + ctx.getResponse().getTime() + " ms"
                                + "\n\n" + ctx.getResponse().asPrettyString(),
                        "text/plain", "Response");
            }
        }
    }
}