package com.example.trafficbot.service;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class BotJobService {

    private static final Logger log = LoggerFactory.getLogger(BotJobService.class);
    private static final Random random = new Random();

    private final BotConfigRepository botConfigRepository;
    private final GoogleSearchSimulationService googleSearchSimulationService;
    private final BingSearchSimulationService bingSearchSimulationService;

    public BotJobService(BotConfigRepository botConfigRepository,
                        GoogleSearchSimulationService googleSearchSimulationService,
                        BingSearchSimulationService bingSearchSimulationService) {
        this.botConfigRepository = botConfigRepository;
        this.googleSearchSimulationService = googleSearchSimulationService;
        this.bingSearchSimulationService = bingSearchSimulationService;
    }

    public void executeJob(BotConfig config) {
        log.info("Starting bot job for config: {} (Agent: {})", config.getConfigName(), config.getAgentName());
        
        String userAgent = config.getUserAgent();
        if (userAgent == null || userAgent.isEmpty()) {
            throw new RuntimeException("UserAgent not set for config: " + config.getConfigName());
        }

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
            boolean useBingSearch = config.getUseBingSearch() != null && config.getUseBingSearch() && 
                    (random.nextInt(100) < config.getBingSearchPercentage());
            
            if (useGoogleSearch && config.getSearchQuery() != null) {
                log.info("Using Google search approach for config: {}", config.getConfigName());
                
                driver.get("https://www.google.com/search?q=" + 
                          java.net.URLEncoder.encode(config.getSearchQuery(), "UTF-8"));
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateScrolling(driver, config.getScrollTimes());
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT COMPLETED | via Google | config={} | agent={} | url={} | title={}", 
                        config.getConfigName(), config.getAgentName(), config.getTargetUrl(), title);
            } else if (useBingSearch && config.getBingSearchQuery() != null) {
                log.info("Using Bing search approach for config: {}", config.getConfigName());
                
                driver.get("https://www.bing.com/search?q=" + 
                          java.net.URLEncoder.encode(config.getBingSearchQuery(), "UTF-8"));
                Thread.sleep(random.nextInt(3000) + 2000);
                
                bingSearchSimulationService.simulateScrolling(driver, config.getScrollTimes());
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                bingSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT COMPLETED | via Bing | config={} | agent={} | url={} | title={}", 
                        config.getConfigName(), config.getAgentName(), config.getTargetUrl(), title);
            } else {
                log.info("Using direct visit approach for config: {}", config.getConfigName());
                
                driver.get(config.getTargetUrl());
                Thread.sleep(random.nextInt(3000) + 2000);
                
                googleSearchSimulationService.simulateUserBehavior(driver, config.getScrollTimes(), config.getClickLinks());
                
                String title = driver.getTitle();
                log.info("VISIT COMPLETED | direct | config={} | agent={} | url={} | title={}", 
                        config.getConfigName(), config.getAgentName(), config.getTargetUrl(), title);
            }

            config.setIsCompleted(true);
            botConfigRepository.save(config);
            log.info("Config marked as completed: {}", config.getConfigName());

        } catch (Exception e) {
            log.error("Error during bot job execution for config {}: {}", config.getConfigName(), e.getMessage(), e);
            throw new RuntimeException("Bot job failed: " + e.getMessage(), e);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }

        try {
            int delayMin = config.getDelayMin();
            int delayMax = config.getDelayMax();
            int delay = delayMin + random.nextInt(delayMax - delayMin + 1);
            log.info("Waiting {} seconds before completing job", delay);
            Thread.sleep(delay * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
