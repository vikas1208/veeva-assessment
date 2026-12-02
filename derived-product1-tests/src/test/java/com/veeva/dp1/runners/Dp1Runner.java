package com.veeva.dp1.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.veeva.dp1.steps", "com.veeva.framework.hooks"},
        plugin = {"pretty", "html:target/cucumber-reports/dp1.html",
                "json:target/cucumber-reports/dp1.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"},
        monochrome = true
)
public class Dp1Runner extends AbstractTestNGCucumberTests {
}
