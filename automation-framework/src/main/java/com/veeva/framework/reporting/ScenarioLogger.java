package com.veeva.framework.reporting;

import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ScenarioLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioLogger.class);

    private ScenarioLogger() {
    }

    public static void info(Scenario scenario, String message) {
        LOGGER.info(message);
        scenario.log(message);
    }

    public static void warn(Scenario scenario, String message) {
        LOGGER.warn(message);
        scenario.log("WARNING: " + message);
    }
}
