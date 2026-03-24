package com.example.trafficbot.service;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Random;

@Service
public class GoogleSearchSimulationService {

    private static final Logger log = LoggerFactory.getLogger(GoogleSearchSimulationService.class);
    private static final Random random = new Random();

    private final BotConfigService botConfigService;

    public GoogleSearchSimulationService(BotConfigService botConfigService) {
        this.botConfigService = botConfigService;
    }

    public void performGoogleSearch(WebDriver driver) throws Exception {
        String searchQuery = botConfigService.getSearchQuery();
        log.info("Starting Google search simulation for query: {}", searchQuery);

        driver.get("https://www.google.com/search?q=" + searchQuery.replace(" ", "+"));
        Thread.sleep(randomDelay(2000, 3000));

        handleCookieConsent(driver);
        Thread.sleep(randomDelay(1000, 2000));

        log.info("Search results loaded, looking for target domain: {}", botConfigService.getTargetDomain());
    }

    public boolean findAndClickTargetWebsite(WebDriver driver) throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            Thread.sleep(2000);
            
            String currentUrl = driver.getCurrentUrl();
            log.info("Current URL after search: {}", currentUrl);
            
            String pageSource = driver.getPageSource();
            if (pageSource.contains("detected unusual traffic") || pageSource.contains("CAPTCHA")) {
                log.error("Google CAPTCHA detected! Cannot proceed with automated search.");
                return false;
            }
            
            List<WebElement> searchResults = findSearchResults(driver, wait);
            
            if (searchResults.isEmpty()) {
                log.warn("No search results found. Page title: {}", driver.getTitle());
                return false;
            }

            log.info("Found {} search result links", searchResults.size());

            for (int i = 0; i < searchResults.size(); i++) {
                try {
                    WebElement link = searchResults.get(i);
                    String href = link.getAttribute("href");

                    if (href != null && href.contains(botConfigService.getTargetDomain())) {
                        log.info("Found target website at position {}: {}", i + 1, href);

                        scrollToElement(driver, link);
                        Thread.sleep(randomDelay(500, 1000));

                        link.click();
                        Thread.sleep(randomDelay(2000, 3000));

                        log.info("Successfully clicked on target website");
                        return true;
                    }
                } catch (Exception e) {
                    log.debug("Error checking link {}: {}", i, e.getMessage());
                }
            }

            log.warn("Target domain {} not found in search results", botConfigService.getTargetDomain());
            return false;

        } catch (Exception e) {
            log.error("Error finding target website: {}", e.getMessage());
            return false;
        }
    }
    
    private List<WebElement> findSearchResults(WebDriver driver, WebDriverWait wait) {
        String[] selectors = {
            "a[href*='://']:not([href*='google.com']):not([href*='youtube.com'])",
            "div#search a[href]",
            "div#rso a[href]",
            "div.g a[href]",
            "div[data-sokoban-container] a[href]",
            "h3 a[href]"
        };
        
        for (String selector : selectors) {
            try {
                List<WebElement> results = driver.findElements(By.cssSelector(selector));
                if (!results.isEmpty()) {
                    log.info("Found {} elements using selector: {}", results.size(), selector);
                    return results.stream()
                        .filter(el -> {
                            try {
                                String href = el.getAttribute("href");
                                return href != null && href.startsWith("http") && 
                                       !href.contains("google.com") && 
                                       !href.contains("youtube.com");
                            } catch (Exception e) {
                                return false;
                            }
                        })
                        .toList();
                }
            } catch (Exception e) {
                log.debug("Selector '{}' failed: {}", selector, e.getMessage());
            }
        }
        
        log.warn("No search results found with any selector");
        return List.of();
    }

    public void simulateScrolling(WebDriver driver, int scrollTimes) throws Exception {
        log.info("Starting scrolling simulation ({} times)", scrollTimes);
        
        for (int i = 0; i < scrollTimes; i++) {
            scrollRandomly(driver);
            Thread.sleep(randomDelay(1000, 2000));
        }
        
        log.info("Scrolling simulation completed");
    }

    public void simulateUserBehavior(WebDriver driver) throws Exception {
        int scrollTimes = botConfigService.getScrollTimes();
        int clickLinks = botConfigService.getClickLinks();
        simulateUserBehavior(driver, scrollTimes, clickLinks);
    }

    public void simulateUserBehavior(WebDriver driver, int scrollTimes, int clickLinks, String targetLinkText) throws Exception {
        if (targetLinkText == null || targetLinkText.trim().isEmpty()) {
            simulateUserBehavior(driver, scrollTimes, clickLinks);
            return;
        }
        
        log.info("Starting user behavior simulation with target link filter: '{}'", targetLinkText);

        Thread.sleep(randomDelay(1000, 2000));

        for (int i = 0; i < scrollTimes; i++) {
            scrollRandomly(driver);
            Thread.sleep(randomDelay(1000, 2000));
        }

        try {
            List<WebElement> allLinks = driver.findElements(
                    By.cssSelector("a[href]:not([href^='#']):not([href^='javascript'])")
            );

            String searchText = targetLinkText.toLowerCase();
            List<WebElement> matchingLinks = allLinks.stream()
                    .filter(link -> {
                        try {
                            String linkText = link.getText().toLowerCase();
                            String linkHref = link.getAttribute("href").toLowerCase();
                            return linkText.contains(searchText) || linkHref.contains(searchText);
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .toList();

            log.info("Found {} links matching '{}' out of {} total links", matchingLinks.size(), targetLinkText, allLinks.size());

            if (!matchingLinks.isEmpty()) {
                int linksToClick = Math.min(clickLinks, matchingLinks.size());
                log.info("Will click {} matching link(s)", linksToClick);

                for (int i = 0; i < linksToClick; i++) {
                    try {
                        int randomIndex = random.nextInt(matchingLinks.size());
                        WebElement link = matchingLinks.get(randomIndex);

                        if (link.isDisplayed() && link.isEnabled()) {
                            String linkText = link.getText();
                            String linkHref = link.getAttribute("href");

                            scrollToElement(driver, link);
                            Thread.sleep(randomDelay(500, 1000));

                            log.info("Clicking matching link: {} ({})", linkText, linkHref);
                            link.click();

                            Thread.sleep(randomDelay(2000, 4000));

                            scrollRandomly(driver);
                            Thread.sleep(randomDelay(1500, 3000));

                            driver.navigate().back();
                            Thread.sleep(randomDelay(1000, 2000));

                            matchingLinks = driver.findElements(
                                    By.cssSelector("a[href]:not([href^='#']):not([href^='javascript'])")
                            ).stream()
                                    .filter(l -> {
                                        try {
                                            String lt = l.getText().toLowerCase();
                                            String lh = l.getAttribute("href").toLowerCase();
                                            return lt.contains(searchText) || lh.contains(searchText);
                                        } catch (Exception e) {
                                            return false;
                                        }
                                    })
                                    .toList();
                        }
                    } catch (Exception e) {
                        log.debug("Error clicking link: {}", e.getMessage());
                    }
                }
            } else {
                log.warn("No links found matching '{}', falling back to random link clicking", targetLinkText);
                simulateUserBehavior(driver, scrollTimes, clickLinks);
                return;
            }
        } catch (Exception e) {
            log.warn("Error during link clicking simulation: {}", e.getMessage());
        }

        scrollRandomly(driver);
        Thread.sleep(randomDelay(2000, 4000));

        log.info("User behavior simulation completed");
    }

    public void simulateUserBehavior(WebDriver driver, int scrollTimes, int clickLinks) throws Exception {
        log.info("Starting user behavior simulation");

        Thread.sleep(randomDelay(1000, 2000));

        for (int i = 0; i < scrollTimes; i++) {
            scrollRandomly(driver);
            Thread.sleep(randomDelay(1000, 2000));
        }

        try {
            List<WebElement> clickableLinks = driver.findElements(
                    By.cssSelector("a[href]:not([href^='#']):not([href^='javascript'])")
            );

            if (!clickableLinks.isEmpty()) {
                int linksToClick = Math.min(clickLinks, clickableLinks.size());
                log.info("Found {} clickable links, will click {}", clickableLinks.size(), linksToClick);

                for (int i = 0; i < linksToClick; i++) {
                    try {
                        int randomIndex = random.nextInt(clickableLinks.size());
                        WebElement link = clickableLinks.get(randomIndex);

                        if (link.isDisplayed() && link.isEnabled()) {
                            String linkText = link.getText();
                            String linkHref = link.getAttribute("href");

                            scrollToElement(driver, link);
                            Thread.sleep(randomDelay(500, 1000));

                            log.info("Clicking link: {} ({})", linkText, linkHref);
                            link.click();

                            Thread.sleep(randomDelay(2000, 4000));

                            scrollRandomly(driver);
                            Thread.sleep(randomDelay(1500, 3000));

                            driver.navigate().back();
                            Thread.sleep(randomDelay(1000, 2000));

                            clickableLinks = driver.findElements(
                                    By.cssSelector("a[href]:not([href^='#']):not([href^='javascript'])")
                            );
                        }
                    } catch (Exception e) {
                        log.debug("Error clicking link: {}", e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Error during link clicking simulation: {}", e.getMessage());
        }

        scrollRandomly(driver);
        Thread.sleep(randomDelay(2000, 4000));

        log.info("User behavior simulation completed");
    }

    private void handleCookieConsent(WebDriver driver) {
        try {
            Thread.sleep(1000);
            
            String[] consentSelectors = {
                "button#L2AGLb",
                "button[id*='accept']",
                "button[id*='consent']",
                "button:contains('Accept all')",
                "button:contains('I agree')",
                "button:contains('Reject all')",
                "div[role='button']:contains('Accept')"
            };
            
            for (String selector : consentSelectors) {
                try {
                    List<WebElement> buttons = driver.findElements(By.cssSelector(selector));
                    if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
                        buttons.get(0).click();
                        Thread.sleep(1000);
                        log.info("Clicked consent button with selector: {}", selector);
                        return;
                    }
                } catch (Exception e) {
                    log.debug("Consent selector '{}' not found or not clickable", selector);
                }
            }
            
            log.debug("No cookie consent dialog found");
        } catch (Exception e) {
            log.debug("Error handling cookie consent: {}", e.getMessage());
        }
    }

    private void typeHumanLike(WebElement element, String text) throws InterruptedException {
        for (char c : text.toCharArray()) {
            element.sendKeys(String.valueOf(c));
            Thread.sleep(randomDelay(50, 150));
        }
    }

    private void scrollToElement(WebDriver driver, WebElement element) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        } catch (Exception e) {
            log.debug("Error scrolling to element: {}", e.getMessage());
        }
    }

    private void scrollRandomly(WebDriver driver) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            int scrollAmount = random.nextInt(500) + 300;
            js.executeScript("window.scrollBy(0, " + scrollAmount + ");");
        } catch (Exception e) {
            log.debug("Error scrolling: {}", e.getMessage());
        }
    }

    private long randomDelay(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
