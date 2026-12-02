package com.veeva.dp1.steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.veeva.dp1.pages.Dp1TicketsPage;
import com.veeva.framework.config.ConfigReader;
import com.veeva.framework.reporting.ArtifactWriter;
import com.veeva.framework.reporting.ScenarioLogger;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Dp1Steps {
    private final Dp1TicketsPage page = new Dp1TicketsPage();
    private Scenario scenario;
    private List<Map<String, String>> slides = new ArrayList<>();

    @Before
    public void captureScenario(Scenario cucumberScenario) {
        scenario = cucumberScenario;
    }

    @Given("the DP1 home page is open")
    public void openDp1() {
        ScenarioLogger.info(scenario,
                "Opening Sixers home page: " + ConfigReader.get("base.url.dp1"));
        page.openHomePage();
        ScenarioLogger.info(scenario, "Sixers home page loaded.");
    }

    @When("I count and inspect the tickets slides")
    public void inspect() throws Exception {
        slides = page.inspectSlides();
        ScenarioLogger.info(scenario, "Found " + slides.size() + " ticket carousel slide(s).");
        for (int i = 0; i < slides.size(); i++) {
            Map<String, String> slide = slides.get(i);
            ScenarioLogger.info(scenario, "Slide " + (i + 1) + ": title='"
                    + slide.get("title") + "', duration='" + slide.get("duration") + "'.");
        }
        Assert.assertFalse(slides.isEmpty(), "No tickets carousel slides were found");

        StringBuilder csv = new StringBuilder("Title,Duration\n");
        for (Map<String, String> slide : slides) {
            csv.append("\"").append(slide.get("title").replace("\"", "\"\"")).append("\",")
                    .append("\"").append(slide.get("duration").replace("\"", "\"\"")).append("\"")
                    .append(System.lineSeparator());
        }
        var artifact = ArtifactWriter.writeText("dp1-tickets-slides.txt", csv.toString());
        scenario.attach(Files.readAllBytes(artifact), "text/plain", artifact.getFileName().toString());
        ScenarioLogger.info(scenario, "Attached slide details: " + artifact.toAbsolutePath());
    }

    @Then("each slide title and duration match the expected test data")
    public void validate() throws Exception {
        JsonNode testData = new ObjectMapper().readTree(
                Dp1Steps.class.getResourceAsStream("/testdata/dp1-tickets.json"));
        JsonNode titles = testData.path("expectedSlideTitles");
        JsonNode durations = testData.path("expectedSlideDurationsSeconds");

        if (!titles.isArray() || titles.isEmpty()) {
            ScenarioLogger.warn(scenario,
                    "Expected slide titles are not configured; validating that slides were found only.");
            Assert.assertTrue(slides.size() >= 1,
                    "Slide inspection did not return a non-empty carousel");
            return;
        }

        ScenarioLogger.info(scenario, "Validating " + slides.size()
                + " slide(s) against " + titles.size() + " expected title(s).");
        Assert.assertEquals(slides.size(), titles.size(), "Unexpected slide count");
        for (int i = 0; i < titles.size(); i++) {
            ScenarioLogger.info(scenario, "Slide " + (i + 1) + " title: expected='"
                    + titles.get(i).asText() + "', actual='" + slides.get(i).get("title") + "'.");
            Assert.assertEquals(slides.get(i).get("title"), titles.get(i).asText(),
                    "Unexpected title at slide " + (i + 1));
        }
        if (durations.isArray() && !durations.isEmpty()) {
            ScenarioLogger.info(scenario, "Validating " + durations.size()
                    + " expected slide duration(s).");
            Assert.assertEquals(slides.size(), durations.size(), "Unexpected duration count");
            for (int i = 0; i < durations.size(); i++) {
                ScenarioLogger.info(scenario, "Slide " + (i + 1) + " duration: expected='"
                        + durations.get(i).asText() + "', actual='"
                        + slides.get(i).get("duration") + "'.");
                Assert.assertTrue(slides.get(i).get("duration").contains(durations.get(i).asText()),
                        "Unexpected duration at slide " + (i + 1));
            }
        }
        ScenarioLogger.info(scenario, "Ticket carousel validation completed.");
    }
}
