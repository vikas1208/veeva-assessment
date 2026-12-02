package com.veeva.cp.steps;

import com.veeva.cp.pages.CoreProductPage;
import com.veeva.framework.reporting.ArtifactWriter;
import com.veeva.framework.reporting.ScenarioLogger;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class CoreProductSteps {
    private final CoreProductPage page = new CoreProductPage();
    private int totalVideos;
    private int oldVideos;
    private Scenario scenario;

    @Before
    public void captureScenario(Scenario cucumberScenario) {
        scenario = cucumberScenario;
    }

    @Given("the CP home page is open")
    public void openCp() {
        page.openHomePage();
    }

    @When("I navigate to Shop and Men's jackets")
    public void openMensJackets() {
        page.openMensJackets();
    }

    @Then("I collect every jacket title price and top seller message to a text artifact")
    public void collectJackets() throws Exception {
        List<Map<String, String>> jackets = page.collectAllJackets();
        StringBuilder report = new StringBuilder("Warriors Men's Jackets\n");
        for (Map<String, String> jacket : jackets) {
            String topSellerMessage = jacket.get("topSeller").isBlank()
                    ? "None displayed" : jacket.get("topSeller");
            report.append("Title: ").append(jacket.get("title")).append(System.lineSeparator())
                    .append("Price: ").append(jacket.get("price")).append(System.lineSeparator())
                    .append("Top Seller Message: ").append(topSellerMessage).append(System.lineSeparator())
                    .append(System.lineSeparator());
        }
        report.append("Total Jackets: ").append(jackets.size()).append(System.lineSeparator());

        var artifact = ArtifactWriter.writeText("warriors-mens-jackets.txt", report.toString());
        byte[] bytes = Files.readAllBytes(artifact);
        scenario.attach(bytes, "text/plain", artifact.getFileName().toString());
        ScenarioLogger.info(scenario, "Jacket products collected across all pages: " + jackets.size());
        Assert.assertFalse(jackets.isEmpty(), "No jacket products were found");
    }

    @When("I open New and Features")
    public void openNews() {
        page.openNewsAndFeatures();
    }

    @Then("I count video feeds and those that are at least 3 days old")
    public void countVideos() {
        totalVideos = page.countVideoFeeds();
        oldVideos = page.countVideoFeedsAtLeastThreeDays();
        ScenarioLogger.info(scenario, "Total video feeds found: " + totalVideos);
        ScenarioLogger.info(scenario, "Video feeds at least 3 days old: " + oldVideos);
        var artifact = ArtifactWriter.writeText("warriors-video-feed-count.txt",
                "Total Video Feeds: " + totalVideos + System.lineSeparator()
                        + "Feeds >= 3 days old: " + oldVideos + System.lineSeparator());
        try {
            scenario.attach(Files.readAllBytes(artifact), "text/plain", artifact.getFileName().toString());
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to attach video count artifact", exception);
        }
        Assert.assertTrue(totalVideos > 0, "No video feeds were found");
        Assert.assertTrue(oldVideos <= totalVideos,
                "The number of feeds at least 3 days old cannot exceed the total feed count");
    }
}
