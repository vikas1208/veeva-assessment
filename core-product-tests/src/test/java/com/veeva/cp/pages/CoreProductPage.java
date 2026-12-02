package com.veeva.cp.pages;

import com.veeva.framework.config.ConfigReader;
import com.veeva.framework.driver.DriverManager;
import com.veeva.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CoreProductPage {
    private static final String SHOP_URL = "https://shop.warriors.com/";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String VISIBLE_NAVIGATION_TEXT_XPATH =
            "//*[self::a or self::button or self::span or self::li]"
                    + "[contains(normalize-space(.),'%s')][not(ancestor::footer)]";
    private static final By SHOP_MENU_ITEM = By.xpath(
            "//*[self::a or self::button][translate(normalize-space(.),'" + UPPERCASE + "','" + LOWERCASE
                    + "')='shop']");
    private static final By MEN_MENU_ITEM = By.xpath(
            "//*[self::a or self::button][translate(normalize-space(.),'" + UPPERCASE + "','" + LOWERCASE
                    + "')='men' or translate(normalize-space(.),'" + UPPERCASE + "','" + LOWERCASE
                    + "')=\"men's\"]");
    private static final By JACKETS_CATEGORY_LINK = By.xpath(
            "//a[translate(normalize-space(.),'" + UPPERCASE + "','" + LOWERCASE + "')='jackets']");
    private static final By OPEN_SHOP_NAVIGATION = By.cssSelector("button[aria-label='Open navigation menu']");
    private static final By RECAPTCHA_CHALLENGE =
            By.cssSelector("iframe[title*='recaptcha challenge']");
    private static final By DISMISS_OVERLAY_BUTTONS = By.xpath(
            "//button[contains(translate(@aria-label,'" + UPPERCASE + "','" + LOWERCASE + "'),'close')"
                    + " or contains(translate(@aria-label,'" + UPPERCASE + "','" + LOWERCASE + "'),'dismiss')"
                    + " or normalize-space(.)='×']");
    private static final By PRODUCT_LINKS = By.cssSelector("a[href*='/p-']");
    private static final By NEXT_PAGE_BUTTON = By.cssSelector("button[aria-label='next page']");
    private static final Pattern TOP_SELLER_MESSAGE = Pattern.compile(
            "(?i)(\\d+\\s+sold\\s+today|in\\s+\\d+\\s+carts?|top\\s+sellers?|almost\\s+gone|clearance)");
    private static final By NEWS_FEATURES_LINK = By.xpath(
            "./following::a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'feature')]");
    private static final By VIDEO_FEED_CARDS = By.xpath(
            "//h3[translate(normalize-space(.),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ')='VIDEOS']"
                    + "/following::ul[1]/li[.//a[contains(@href,'/warriors/videos/')]]");
    private static final By VIDEO_FEED_AGE = By.cssSelector("time");
    private static final Pattern RELATIVE_AGE = Pattern.compile(
            "^(\\d+)\\s*(seconds?|secs?|s|minutes?|mins?|m|hours?|hrs?|h|days?|d|weeks?|w|months?|mos?|years?|yrs?|y)"
                    + "(?:\\s+ago)?$",
            Pattern.CASE_INSENSITIVE);

    private final WebDriver driver = DriverManager.get();
    private final int timeout = ConfigReader.getInt("explicit.wait.seconds", 20);

    public void openHomePage() {
        driver.navigate().to(ConfigReader.get("base.url.cp"));
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    public void openMensJackets() {
        waitForManualCaptchaCompletion();
        dismissBlockingOverlay();
        WebElement shop = firstVisible(SHOP_MENU_ITEM);
        if (shop != null) {
            new Actions(driver).moveToElement(shop).pause(Duration.ofMillis(300)).perform();
            WebElement men = firstVisible(MEN_MENU_ITEM);
            if (men != null) {
                clickAndSwitchToNewWindow(men);
            } else {
                clickAndSwitchToNewWindow(shop);
            }
        }

        if (!driver.getCurrentUrl().startsWith(SHOP_URL)) {
            driver.navigate().to(SHOP_URL);
            WaitUtils.waitForPageLoad(driver, timeout);
        }

        ensureShopPageAccessible();
        openJacketsFromShopNavigation();
        WaitUtils.visible(driver, PRODUCT_LINKS, timeout);
    }

    private void waitForManualCaptchaCompletion() {
        if (driver.findElements(RECAPTCHA_CHALLENGE).isEmpty()) {
            return;
        }
        try {
            new WebDriverWait(driver, Duration.ofMinutes(2))
                    .until(currentDriver -> currentDriver.findElements(RECAPTCHA_CHALLENGE).isEmpty());
        } catch (TimeoutException exception) {
            throw new IllegalStateException(
                    "Complete the CAPTCHA manually in the Selenium browser before running the jackets scenario.",
                    exception);
        }
    }

    private void ensureShopPageAccessible() {
        if (driver.getTitle().equalsIgnoreCase("Access Denied")
                || driver.getPageSource().contains("Access Denied")) {
            throw new IllegalStateException(
                    "The Warriors shop denied this automated browser request. Verify access in a normal browser; "
                            + "the test will not attempt to bypass the site's protection.");
        }
    }

    private void dismissBlockingOverlay() {
        WebElement dismiss = firstVisible(DISMISS_OVERLAY_BUTTONS);
        if (dismiss != null && dismiss.isEnabled()) {
            dismiss.click();
        }
    }

    private void clickAndSwitchToNewWindow(WebElement element) {
        Set<String> existingWindows = driver.getWindowHandles();
        boolean opensNewWindow = "_blank".equalsIgnoreCase(element.getAttribute("target"));
        element.click();
        if (opensNewWindow) {
            new WebDriverWait(driver, Duration.ofSeconds(timeout)).until(
                    currentDriver -> currentDriver.getWindowHandles().size() > existingWindows.size());
            for (String window : driver.getWindowHandles()) {
                if (!existingWindows.contains(window)) {
                    driver.switchTo().window(window);
                    break;
                }
            }
        }
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    public List<Map<String, String>> collectAllJackets() {
        List<Map<String, String>> jackets = new ArrayList<>();
        Set<String> collectedProducts = new HashSet<>();
        Set<String> visitedPages = new HashSet<>();

        while (true) {
            List<WebElement> productLinks = productTitleLinks();
            if (productLinks.isEmpty()) {
                throw new IllegalStateException("No jacket products were found on the current page");
            }

            String firstProductOnPage = productLinks.get(0).getAttribute("href");
            if (!visitedPages.add(firstProductOnPage)) {
                break;
            }

            for (WebElement productLink : productLinks) {
                String productUrl = productLink.getAttribute("href");
                if (!collectedProducts.add(productUrl)) {
                    continue;
                }

                String title = productTitle(productLink);
                WebElement productContext = findProductContext(productLink);
                String price = productPrice(productContext);
                if (title.isBlank() || price.isBlank()) {
                    throw new IllegalStateException("Missing jacket title or price for product: " + productUrl);
                }

                Map<String, String> item = new LinkedHashMap<>();
                item.put("title", title);
                item.put("price", price);
                item.put("topSeller", topSellerMessage(productLink));
                jackets.add(item);
            }

            WebElement enabledNext = driver.findElements(NEXT_PAGE_BUTTON).stream()
                    .filter(WebElement::isDisplayed)
                    .filter(WebElement::isEnabled)
                    .findFirst().orElse(null);
            if (enabledNext == null) {
                break;
            }

            String previousFirstProduct = firstProductOnPage;
            WaitUtils.scrollIntoView(driver, enabledNext);
            enabledNext.click();
            new WebDriverWait(driver, Duration.ofSeconds(timeout)).until(currentDriver -> {
                try {
                    List<WebElement> currentProducts = currentDriver.findElements(PRODUCT_LINKS).stream()
                            .filter(WebElement::isDisplayed)
                            .toList();
                    return !currentProducts.isEmpty()
                            && !previousFirstProduct.equals(currentProducts.get(0).getAttribute("href"));
                } catch (StaleElementReferenceException exception) {
                    return false;
                }
            });
        }
        return jackets;
    }

    private void openJacketsFromShopNavigation() {
        WebElement jackets = firstVisible(JACKETS_CATEGORY_LINK);
        if (jackets == null) {
            WebElement openNavigation = firstVisible(OPEN_SHOP_NAVIGATION);
            if (openNavigation != null) {
                openNavigation.click();
            }

            WebElement men = firstVisible(MEN_MENU_ITEM);
            if (men != null) {
                if ("button".equalsIgnoreCase(men.getTagName())) {
                    men.click();
                } else {
                    new Actions(driver).moveToElement(men).pause(Duration.ofMillis(300)).perform();
                }
            }
            jackets = WaitUtils.visible(driver, JACKETS_CATEGORY_LINK, timeout);
        }

        jackets.click();
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    private List<WebElement> productTitleLinks() {
        return driver.findElements(PRODUCT_LINKS).stream()
                .filter(WebElement::isDisplayed)
                .filter(link -> !productTitle(link).isBlank())
                .toList();
    }

    private String productTitle(WebElement productLink) {
        String title = productLink.getText().trim();
        if (!title.isBlank()) {
            return title;
        }
        String accessibleTitle = productLink.getAttribute("aria-label");
        if (accessibleTitle != null && !accessibleTitle.isBlank()) {
            return accessibleTitle.trim();
        }
        return productLink.findElements(By.cssSelector("img")).stream()
                .map(image -> image.getAttribute("alt"))
                .filter(alt -> alt != null && !alt.isBlank())
                .findFirst().orElse("");
    }

    private WebElement findProductContext(WebElement productLink) {
        for (int level = 1; level <= 10; level++) {
            List<WebElement> ancestors = productLink.findElements(By.xpath("./ancestor::*[" + level + "]"));
            if (ancestors.isEmpty()) {
                break;
            }
            WebElement ancestor = ancestors.get(0);
            Set<String> productUrls = new HashSet<>();
            for (WebElement link : ancestor.findElements(PRODUCT_LINKS)) {
                productUrls.add(link.getAttribute("href"));
            }
            if (productUrls.size() > 1) {
                break;
            }
            if (productUrls.size() == 1 && ancestor.getText().contains("$")) {
                return ancestor;
            }
        }
        throw new IllegalStateException("Unable to find the product details for " + productLink.getAttribute("href"));
    }

    private String productPrice(WebElement productContext) {
        return productContext.getText().lines()
                .map(String::trim)
                .filter(line -> line.contains("$"))
                .findFirst()
                .orElse("");
    }

    private String topSellerMessage(WebElement productLink) {
        for (int level = 1; level <= 10; level++) {
            List<WebElement> ancestors = productLink.findElements(By.xpath("./ancestor::*[" + level + "]"));
            if (ancestors.isEmpty()) {
                break;
            }
            WebElement ancestor = ancestors.get(0);
            Set<String> productUrls = new HashSet<>();
            for (WebElement link : ancestor.findElements(PRODUCT_LINKS)) {
                productUrls.add(link.getAttribute("href"));
            }
            if (productUrls.size() > 1) {
                break;
            }
            Matcher message = TOP_SELLER_MESSAGE.matcher(ancestor.getText());
            if (productUrls.size() == 1 && message.find()) {
                return message.group(1).trim();
            }
        }
        return "";
    }

    public void openNewsAndFeatures() {
        WebElement news = findVisibleText("News");
        if (news == null) {
            news = findVisibleText("Features");
        }
        if (news == null) {
            driver.navigate().to("https://www.nba.com/warriors/news");
            return;
        }
        new Actions(driver).moveToElement(news).pause(java.time.Duration.ofMillis(300)).perform();
        try {
            WebElement features = news.findElement(NEWS_FEATURES_LINK);
            features.click();
        } catch (RuntimeException exception) {
            driver.navigate().to("https://www.nba.com/warriors/news");
        }
        WaitUtils.waitForPageLoad(driver, timeout);
    }

    public int countVideoFeeds() {
        return videoFeedCards().size();
    }

    public int countVideoFeedsAtLeastThreeDays() {
        int count = 0;
        for (WebElement feed : videoFeedCards()) {
            if (isAtLeastThreeDaysOld(feed)) {
                count++;
            }
        }
        return count;
    }

    private List<WebElement> videoFeedCards() {
        return driver.findElements(VIDEO_FEED_CARDS).stream()
                .filter(WebElement::isDisplayed)
                .toList();
    }

    private boolean isAtLeastThreeDaysOld(WebElement feed) {
        List<WebElement> ageLabels = feed.findElements(VIDEO_FEED_AGE).stream()
                .filter(WebElement::isDisplayed)
                .toList();
        if (ageLabels.isEmpty()) {
            throw new IllegalStateException("Video feed card does not contain a visible age label");
        }

        WebElement ageElement = ageLabels.get(0);
        String label = ageElement.getText().trim();
        Matcher relativeAge = RELATIVE_AGE.matcher(label);
        if (relativeAge.matches()) {
            String unit = relativeAge.group(2).toLowerCase(Locale.ROOT);
            long amount = Long.parseLong(relativeAge.group(1));
            long ageInMinutes = switch (unit) {
                case "s", "sec", "secs", "second", "seconds" -> amount / 60;
                case "m", "min", "mins", "minute", "minutes" -> amount;
                case "h", "hr", "hrs", "hour", "hours" -> amount * 60;
                case "d", "day", "days" -> amount * 24 * 60;
                case "w", "week", "weeks" -> amount * 7 * 24 * 60;
                case "mo", "month", "months", "y", "yr", "yrs", "year", "years" -> amount * 30 * 24 * 60;
                default -> throw new IllegalStateException("Unsupported video age unit: " + unit);
            };
            return ageInMinutes >= 3 * 24 * 60;
        }

        return isAtLeastThreeDaysOldFromDate(ageElement.getAttribute("datetime"), label);
    }

    private boolean isAtLeastThreeDaysOldFromDate(String dateValue, String label) {
        if (dateValue == null || dateValue.isBlank()) {
            throw new IllegalStateException("Unsupported video age label: " + label);
        }
        LocalDate publishedDate;
        try {
            publishedDate = LocalDate.parse(dateValue,
                    java.time.format.DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH));
        } catch (java.time.format.DateTimeParseException exception) {
            try {
                publishedDate = LocalDate.parse(dateValue.substring(0, 10));
            } catch (java.time.format.DateTimeParseException | IndexOutOfBoundsException fallbackException) {
                throw new IllegalStateException("Unable to parse video publish date: " + dateValue,
                        fallbackException);
            }
        }
        return ChronoUnit.DAYS.between(publishedDate, LocalDate.now()) >= 3;
    }

    private WebElement findVisibleText(String text) {
        By locator = By.xpath(String.format(VISIBLE_NAVIGATION_TEXT_XPATH, text));
        return driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst().orElse(null);
    }

    private WebElement firstVisible(By locator) {
        return driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst().orElse(null);
    }
}
