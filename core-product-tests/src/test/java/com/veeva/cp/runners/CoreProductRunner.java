package com.veeva.cp.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.veeva.cp.steps", "com.veeva.framework.hooks"},
        plugin = {"pretty", "html:target/cucumber-reports/cp.html",
                "json:target/cucumber-reports/cp.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"},
        monochrome = true
)
public class CoreProductRunner extends AbstractTestNGCucumberTests {
}
