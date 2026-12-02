package com.veeva.dp2.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.veeva.dp2.steps", "com.veeva.framework.hooks"},
        plugin = {"pretty", "html:target/cucumber-reports/dp2.html",
                "json:target/cucumber-reports/dp2.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"},
        monochrome = true
)
public class Dp2Runner extends AbstractTestNGCucumberTests {
}
