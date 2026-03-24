package com.example.trafficbot.service;

import com.example.trafficbot.entity.BotConfig;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.apache.hc.core5.http.HttpHost;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class SeleniumVisitService {

    private static final Logger log = LoggerFactory.getLogger(SeleniumVisitService.class);
    private static final Random random = new Random();

    private final UserAgentRotationService userAgentRotationService;
    private final GoogleSearchSimulationService googleSearchSimulationService;
    private final BingSearchSimulationService bingSearchSimulationService;
    private final BotConfigService botConfigService;

    public SeleniumVisitService(
            UserAgentRotationService userAgentRotationService,
            GoogleSearchSimulationService googleSearchSimulationService,
            BingSearchSimulationService bingSearchSimulationService,
            BotConfigService botConfigService
    ) {
        this.userAgentRotationService = userAgentRotationService;
        this.googleSearchSimulationService = googleSearchSimulationService;
        this.bingSearchSimulationService = bingSearchSimulationService;
        this.botConfigService = botConfigService;
    }

    public void visitOnce() throws Exception {
        Map<String, String> headers = userAgentRotationService.getRandomHeaders();
        String userAgent = headers.get("User-Agent");

        ChromeOptions options = new ChromeOptions();
        if (botConfigService.isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("user-agent=" + userAgent);
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-web-security");
        options.addArguments("--disable-features=IsolateOrigins,site-per-process");
        options.addArguments("--lang=en-US");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        WebDriver driver = null;
        try {
            driver = new ChromeDriver(options);
            
            boolean useGoogleSearch = botConfigService.isUseGoogleSearch() && 
                    (random.nextInt(100) < botConfigService.getSearchPercentage());
            boolean useBingSearch = botConfigService.isUseBingSearch() && 
                    (random.nextInt(100) < botConfigService.getBingSearchPercentage());
            
            if (useGoogleSearch) {
                googleSearchSimulationService.performGoogleSearch(driver);
                
                boolean foundAndClicked = googleSearchSimulationService.findAndClickTargetWebsite(driver);
                
                if (foundAndClicked) {
                    googleSearchSimulationService.simulateUserBehavior(driver);
                    
                    String currentUrl = driver.getCurrentUrl();
                    String title = driver.getTitle();
                    log.info("VISIT | via Google search | url={} | ua={} | title={}",
                            currentUrl,
                            userAgent.substring(0, Math.min(50, userAgent.length())),
                            title
                    );
                } else {
                    log.warn("Target website not found in Google search results, visiting directly");
                    driver.get(botConfigService.getTargetUrl());
                    Thread.sleep(random.nextInt(3000) + 2000);
                }
            } else if (useBingSearch) {
                bingSearchSimulationService.performBingSearch(driver);
                
                boolean foundAndClicked = bingSearchSimulationService.findAndClickTargetWebsite(driver);
                
                if (foundAndClicked) {
                    bingSearchSimulationService.simulateUserBehavior(driver);
                    
                    String currentUrl = driver.getCurrentUrl();
                    String title = driver.getTitle();
                    log.info("VISIT | via Bing search | url={} | ua={} | title={}",
                            currentUrl,
                            userAgent.substring(0, Math.min(50, userAgent.length())),
                            title
                    );
                } else {
                    log.warn("Target website not found in Bing search results, visiting directly");
                    driver.get(botConfigService.getTargetUrl());
                    Thread.sleep(random.nextInt(3000) + 2000);
                }
            } else {
                driver.get(botConfigService.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateUserBehavior(driver);
                
                String title = driver.getTitle();
                log.info("VISIT | direct | ua={} | title={}",
                        userAgent.substring(0, Math.min(50, userAgent.length())),
                        title
                );
            }

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }

        int delayMin = botConfigService.getDelayMin();
        int delayMax = botConfigService.getDelayMax();
        int delay = delayMin + random.nextInt(delayMax - delayMin + 1);
        Thread.sleep(delay * 1000L);
    }

    public void visitWithConfig(BotConfig config) throws Exception {
        String userAgent = config.getUserAgent();

        ChromeOptions options = new ChromeOptions();
        if (config.getHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("user-agent=" + userAgent);
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-web-security");
        options.addArguments("--disable-features=IsolateOrigins,site-per-process");
        options.addArguments("--lang=en-US");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        WebDriver driver = null;
        try {
            driver = new ChromeDriver(options);
            
            boolean useGoogleSearch = config.getUseGoogleSearch() && 
                    (random.nextInt(100) < config.getSearchPercentage());
            boolean useBingSearch = config.getUseBingSearch() && 
                    (random.nextInt(100) < config.getBingSearchPercentage());
            
            if (useGoogleSearch && config.getSearchQuery() != null) {
                log.info("Using Google search approach");
                
                driver.get("https://www.google.com/search?q=" + 
                          java.net.URLEncoder.encode(config.getSearchQuery(), "UTF-8"));
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateScrolling(driver, config.getScrollTimes());
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT | via Google | url={} | ua={} | title={}",
                        config.getTargetUrl(),
                        userAgent.substring(0, Math.min(50, userAgent.length())),
                        title
                );
            } else if (useBingSearch && config.getBingSearchQuery() != null) {
                log.info("Using Bing search approach");
                
                driver.get("https://www.bing.com/search?q=" + 
                          java.net.URLEncoder.encode(config.getBingSearchQuery(), "UTF-8"));
                Thread.sleep(random.nextInt(3000) + 2000);
                
                bingSearchSimulationService.simulateScrolling(driver, config.getScrollTimes());
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                bingSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT | via Bing | url={} | ua={} | title={}",
                        config.getTargetUrl(),
                        userAgent.substring(0, Math.min(50, userAgent.length())),
                        title
                );
            } else {
                log.info("Using direct visit approach");
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT | direct | url={} | ua={} | title={}",
                        config.getTargetUrl(),
                        userAgent.substring(0, Math.min(50, userAgent.length())),
                        title
                );
            }

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }

        int delayMin = config.getDelayMin();
        int delayMax = config.getDelayMax();
        int delay = delayMin + random.nextInt(delayMax - delayMin + 1);
        Thread.sleep(delay * 1000L);
    }
}
