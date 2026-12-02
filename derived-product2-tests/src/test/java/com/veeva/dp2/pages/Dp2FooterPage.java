package com.veeva.dp2.pages;

import com.veeva.framework.config.ConfigReader;
import com.veeva.framework.driver.DriverManager;
import com.veeva.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dp2FooterPage {
    private static final By FOOTER = By.tagName("footer");
    private static final By FOOTER_LINKS = By.xpath(".//a[@href]");

    private final WebDriver driver = DriverManager.get();
    private final int timeout = ConfigReader.getInt("explicit.wait.seconds", 20);

    public void openHomePage() {
        driver.navigate().to(ConfigReader.get("base.url.dp2"));
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    public List<Map<String, String>> collectFooterLinks() {
        List<WebElement> footers = driver.findElements(FOOTER);
        if (footers.isEmpty()) {
            throw new IllegalStateException("Footer element was not found");
        }
        WebElement footer = footers.stream().filter(WebElement::isDisplayed)
                .findFirst().orElse(footers.get(0));
        WaitUtils.scrollIntoView(driver, footer);

        List<Map<String, String>> links = new ArrayList<>();
        for (WebElement link : footer.findElements(FOOTER_LINKS)) {
            String href = link.getAttribute("href");
            String text = link.getText().trim();
            if (href != null && !href.isBlank()) {
                Map<String, String> item = new LinkedHashMap<>();
                item.put("text", text.isBlank() ? "(no text)" : text);
                item.put("href", href);
                links.add(item);
            }
        }
        return links;
    }
}
