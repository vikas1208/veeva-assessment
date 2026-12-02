package com.veeva.dp2.steps;

import com.veeva.dp2.pages.Dp2FooterPage;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Dp2Steps {
    private final Dp2FooterPage page = new Dp2FooterPage();
    private Scenario scenario;
    private List<Map<String, String>> links = new ArrayList<>();

    @Before
    public void captureScenario(Scenario cucumberScenario) {
        scenario = cucumberScenario;
    }

    @Given("the DP2 home page is open")
    public void openDp2() {
        ScenarioLogger.info(scenario,
                "Opening Bulls home page: " + ConfigReader.get("base.url.dp2"));
        page.openHomePage();
        ScenarioLogger.info(scenario, "Bulls home page loaded.");
    }

    @When("I scroll to the footer and collect its links")
    public void collectLinks() {
        links = page.collectFooterLinks();
        ScenarioLogger.info(scenario, "Collected " + links.size() + " footer hyperlink(s).");
        for (int i = 0; i < links.size(); i++) {
            Map<String, String> link = links.get(i);
            ScenarioLogger.info(scenario, "Footer link " + (i + 1) + ": '"
                    + link.get("text") + "' -> " + link.get("href"));
        }
        Assert.assertFalse(links.isEmpty(), "No footer hyperlinks were found");
    }

    @Then("I write a CSV report and identify duplicate hyperlinks")
    public void writeReport() throws Exception {
        StringBuilder csv = new StringBuilder("Link Text,Hyperlink,Duplicate\n");
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Map<String, String> link : links) {
            String normalized = link.get("href").toLowerCase(Locale.ROOT);
            counts.put(normalized, counts.getOrDefault(normalized, 0) + 1);
        }
        for (Map<String, String> link : links) {
            String normalized = link.get("href").toLowerCase(Locale.ROOT);
            csv.append("\"").append(link.get("text").replace("\"", "\"\"")).append("\",")
                    .append("\"").append(link.get("href").replace("\"", "\"\"")).append("\",")
                    .append(counts.get(normalized) > 1 ? "YES" : "NO").append(System.lineSeparator());
        }
        var artifact = ArtifactWriter.writeCsv("bulls-footer-links.csv", csv.toString());
        scenario.attach(Files.readAllBytes(artifact), "text/csv", artifact.getFileName().toString());

        long duplicateCount = counts.values().stream().filter(count -> count > 1).count();
        ScenarioLogger.info(scenario, "CSV artifact attached: " + artifact.toAbsolutePath());
        ScenarioLogger.info(scenario, "Found " + duplicateCount
                + " hyperlink URL(s) that appear more than once.");
        counts.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .forEach(entry -> ScenarioLogger.warn(scenario,
                        "Duplicate footer URL (" + entry.getValue() + " occurrences): "
                                + links.stream()
                                .filter(link -> link.get("href").equalsIgnoreCase(entry.getKey()))
                                .map(link -> link.get("href"))
                                .findFirst()
                                .orElse(entry.getKey())));
    }
}
