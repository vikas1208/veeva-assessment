package com.veeva.dp1.pages;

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

public class Dp1TicketsPage {
    private static final List<By> SLIDES = List.of(
            By.cssSelector("[aria-roledescription='slide']"),
            By.cssSelector("[role='group'][aria-label]"),
            By.cssSelector("[class*='carousel'] [class*='slide']"),
            By.cssSelector("[class*='swiper-slide']"),
            By.xpath("//*[contains(normalize-space(.),'Tickets')]/following::*[@role='group'][1]"));
    private static final By SLIDE_TITLES = By.cssSelector("h1, h2, h3, h4");
    private static final By SLIDE_TITLE_CLASSES =
            By.cssSelector("[class*='title'], [class*='heading']");

    private final WebDriver driver = DriverManager.get();
    private final int timeout = ConfigReader.getInt("explicit.wait.seconds", 20);

    public void openHomePage() {
        driver.navigate().to(ConfigReader.get("base.url.dp1"));
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    public List<Map<String, String>> inspectSlides() {
        List<WebElement> slides = findSlides();
        List<Map<String, String>> result = new ArrayList<>();
        for (int i = 0; i < slides.size(); i++) {
            WebElement slide = slides.get(i);
            WaitUtils.scrollIntoView(driver, slide);
            Map<String, String> item = new LinkedHashMap<>();
            item.put("title", firstText(slide));
            item.put("duration", findDuration(slide, i));
            result.add(item);
        }
        return result;
    }

    private List<WebElement> findSlides() {
        for (By selector : SLIDES) {
            List<WebElement> matches = driver.findElements(selector).stream()
                    .filter(WebElement::isDisplayed).toList();
            if (!matches.isEmpty()) {
                return matches;
            }
        }
        return List.of();
    }

    private String firstText(WebElement slide) {
        for (By selector : List.of(SLIDE_TITLES, SLIDE_TITLE_CLASSES)) {
            for (WebElement element : slide.findElements(selector)) {
                if (element.isDisplayed() && !element.getText().isBlank()) {
                    return element.getText().trim();
                }
            }
        }
        return slide.getText().lines().findFirst().orElse("").trim();
    }

    private String findDuration(WebElement slide, int index) {
        String aria = slide.getAttribute("aria-label");
        if (aria != null && aria.matches(".*\\d+.*")) {
            return aria.replaceAll("[^0-9]", "");
        }
        String dataDuration = slide.getAttribute("data-duration");
        if (dataDuration != null) {
            return dataDuration;
        }
        Object styleDuration = ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("const s=getComputedStyle(arguments[0]); "
                        + "return s.animationDuration || s.transitionDuration;", slide);
        if (styleDuration != null) {
            String duration = styleDuration.toString();
            if (!duration.equals("0s")) {
                return duration;
            }
        }
        return "slide-" + (index + 1);
    }
}
