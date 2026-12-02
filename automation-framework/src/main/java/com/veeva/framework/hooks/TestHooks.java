package com.veeva.framework.hooks;

import com.veeva.framework.config.ConfigReader;
import com.veeva.framework.driver.DriverFactory;
import com.veeva.framework.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.time.Duration;

public class TestHooks {
    @Before(order = 0)
    public void startBrowser() {
        String browser = ConfigReader.get("browser", "chrome");
        System.setProperty("headless", ConfigReader.get("headless", "false"));
        DriverManager.set(DriverFactory.create(browser));
        DriverManager.get().manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("implicit.wait.seconds", 5)));
        DriverManager.get().manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("page.load.timeout.seconds", 60)));
    }

    @After(order = 0)
    public void captureAndQuit(Scenario scenario) {
        if (scenario.isFailed() && DriverManager.get() != null) {
            byte[] screenshot = ((TakesScreenshot) DriverManager.get())
                    .getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Failure screenshot");
        }
        DriverManager.quit();
    }
}
