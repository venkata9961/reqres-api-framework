package com.automation.reqres.runners;


import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"com.automation.reqres.StepDefinition"},
    plugin = {
        "pretty",
        "html:target/failed-cucumber-report.html",
        "json:target/failed-cucumber-report.json"
    },
    monochrome = true,
    tags = "@verify"
)
public class FailedRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
