package com.example.trafficbot.service;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MultiWebsiteJobService {

    private static final Logger log = LoggerFactory.getLogger(MultiWebsiteJobService.class);
    private static final Random random = new Random();

    private final Map<String, AtomicBoolean> runningJobs = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> iterationCounters = new ConcurrentHashMap<>();
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    private final UserAgentPoolService userAgentPoolService;
    private final GoogleSearchSimulationService googleSearchSimulationService;
    private final BingSearchSimulationService bingSearchSimulationService;

    public MultiWebsiteJobService(UserAgentPoolService userAgentPoolService,
                                  GoogleSearchSimulationService googleSearchSimulationService,
                                  BingSearchSimulationService bingSearchSimulationService) {
        this.userAgentPoolService = userAgentPoolService;
        this.googleSearchSimulationService = googleSearchSimulationService;
        this.bingSearchSimulationService = bingSearchSimulationService;
    }

    public Map<String, Object> executeDirectVisit(List<String> targetUrls, int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting DIRECT VISIT job for {} websites", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "DIRECT_VISIT");
        results.put("totalWebsites", targetUrls.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (String targetUrl : targetUrls) {
            try {
                executeSingleDirectVisit(targetUrl, scrollTimes, clickLinks, headless, "");
                successCount++;
                log.info("Direct visit SUCCESS for: {}", targetUrl);
            } catch (Exception e) {
                failCount++;
                log.error("Direct visit FAILED for {}: {}", targetUrl, e.getMessage());
            }
            
            randomDelay(2000, 5000);
        }
        
        results.put("successCount", successCount);
        results.put("failCount", failCount);
        results.put("status", failCount == 0 ? "COMPLETED" : "COMPLETED_WITH_ERRORS");
        
        return results;
    }

    public Map<String, Object> executeGoogleSearchVisit(List<String> targetUrls, List<String> targetDomains, 
                                                         String searchKeyword, int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting GOOGLE SEARCH job for {} websites with keyword: {}", targetUrls.size(), searchKeyword);
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "GOOGLE_SEARCH");
        results.put("searchKeyword", searchKeyword);
        results.put("totalWebsites", targetUrls.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < targetUrls.size(); i++) {
            String targetUrl = targetUrls.get(i);
            String targetDomain = (targetDomains != null && i < targetDomains.size()) 
                    ? targetDomains.get(i) 
                    : extractDomain(targetUrl);
            
            try {
                executeSingleGoogleSearchVisit(targetUrl, targetDomain, searchKeyword, scrollTimes, clickLinks, headless, "");
                successCount++;
                log.info("Google search visit SUCCESS for: {}", targetUrl);
            } catch (Exception e) {
                failCount++;
                log.error("Google search visit FAILED for {}: {}", targetUrl, e.getMessage());
            }
            
            randomDelay(3000, 7000);
        }
        
        results.put("successCount", successCount);
        results.put("failCount", failCount);
        results.put("status", failCount == 0 ? "COMPLETED" : "COMPLETED_WITH_ERRORS");
        
        return results;
    }

    public Map<String, Object> executeGoogleSearchVisitMultiKeywords(List<String> targetUrls, List<String> targetDomains, 
                                                                      List<String> searchKeywords, int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting GOOGLE SEARCH job for {} websites with multiple keywords", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "GOOGLE_SEARCH_MULTI");
        results.put("totalWebsites", targetUrls.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < targetUrls.size(); i++) {
            String targetUrl = targetUrls.get(i);
            String targetDomain = (targetDomains != null && i < targetDomains.size()) 
                    ? targetDomains.get(i) 
                    : extractDomain(targetUrl);
            String keyword = (searchKeywords != null && i < searchKeywords.size()) 
                    ? searchKeywords.get(i) 
                    : "";
            
            try {
                executeSingleGoogleSearchVisit(targetUrl, targetDomain, keyword, scrollTimes, clickLinks, headless, "");
                successCount++;
                log.info("Google search visit SUCCESS for: {} with keyword: {}", targetUrl, keyword);
            } catch (Exception e) {
                failCount++;
                log.error("Google search visit FAILED for {}: {}", targetUrl, e.getMessage());
            }
            
            randomDelay(3000, 7000);
        }
        
        results.put("successCount", successCount);
        results.put("failCount", failCount);
        results.put("status", failCount == 0 ? "COMPLETED" : "COMPLETED_WITH_ERRORS");
        
        return results;
    }

    public Map<String, Object> executeBingSearchVisit(List<String> targetUrls, List<String> targetDomains,
                                                       String searchKeyword, int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting BING SEARCH job for {} websites with keyword: {}", targetUrls.size(), searchKeyword);
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "BING_SEARCH");
        results.put("searchKeyword", searchKeyword);
        results.put("totalWebsites", targetUrls.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < targetUrls.size(); i++) {
            String targetUrl = targetUrls.get(i);
            String targetDomain = (targetDomains != null && i < targetDomains.size()) 
                    ? targetDomains.get(i) 
                    : extractDomain(targetUrl);
            
            try {
                executeSingleBingSearchVisit(targetUrl, targetDomain, searchKeyword, scrollTimes, clickLinks, headless, "");
                successCount++;
                log.info("Bing search visit SUCCESS for: {}", targetUrl);
            } catch (Exception e) {
                failCount++;
                log.error("Bing search visit FAILED for {}: {}", targetUrl, e.getMessage());
            }
            
            randomDelay(3000, 7000);
        }
        
        results.put("successCount", successCount);
        results.put("failCount", failCount);
        results.put("status", failCount == 0 ? "COMPLETED" : "COMPLETED_WITH_ERRORS");
        
        return results;
    }

    public Map<String, Object> executeBingSearchVisitMultiKeywords(List<String> targetUrls, List<String> targetDomains,
                                                                    List<String> searchKeywords, int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting BING SEARCH job for {} websites with multiple keywords", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "BING_SEARCH_MULTI");
        results.put("totalWebsites", targetUrls.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < targetUrls.size(); i++) {
            String targetUrl = targetUrls.get(i);
            String targetDomain = (targetDomains != null && i < targetDomains.size()) 
                    ? targetDomains.get(i) 
                    : extractDomain(targetUrl);
            String keyword = (searchKeywords != null && i < searchKeywords.size()) 
                    ? searchKeywords.get(i) 
                    : "";
            
            try {
                executeSingleBingSearchVisit(targetUrl, targetDomain, keyword, scrollTimes, clickLinks, headless, "");
                successCount++;
                log.info("Bing search visit SUCCESS for: {} with keyword: {}", targetUrl, keyword);
            } catch (Exception e) {
                failCount++;
                log.error("Bing search visit FAILED for {}: {}", targetUrl, e.getMessage());
            }
            
            randomDelay(3000, 7000);
        }
        
        results.put("successCount", successCount);
        results.put("failCount", failCount);
        results.put("status", failCount == 0 ? "COMPLETED" : "COMPLETED_WITH_ERRORS");
        
        return results;
    }

    public Map<String, Object> executeAllThreeJobs(List<String> targetUrls, List<String> targetDomains,
                                                    String googleKeyword, String bingKeyword,
                                                    int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting ALL THREE JOBS (Direct + Google + Bing) for {} websites", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "ALL_THREE");
        results.put("totalWebsites", targetUrls.size());
        
        Map<String, Object> directResults = executeDirectVisit(targetUrls, scrollTimes, clickLinks, headless);
        results.put("directVisitResults", directResults);
        
        randomDelay(5000, 10000);
        
        Map<String, Object> googleResults = executeGoogleSearchVisit(targetUrls, targetDomains, googleKeyword, scrollTimes, clickLinks, headless);
        results.put("googleSearchResults", googleResults);
        
        randomDelay(5000, 10000);
        
        Map<String, Object> bingResults = executeBingSearchVisit(targetUrls, targetDomains, bingKeyword, scrollTimes, clickLinks, headless);
        results.put("bingSearchResults", bingResults);
        
        results.put("status", "COMPLETED");
        
        return results;
    }

    public Map<String, Object> executeAllThreeJobsMultiKeywords(List<String> targetUrls, List<String> targetDomains,
                                                                 List<String> googleKeywords, List<String> bingKeywords,
                                                                 int scrollTimes, int clickLinks, boolean headless) {
        log.info("Starting ALL THREE JOBS (Direct + Google + Bing) for {} websites with multiple keywords", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "ALL_THREE_MULTI");
        results.put("totalWebsites", targetUrls.size());
        
        Map<String, Object> directResults = executeDirectVisit(targetUrls, scrollTimes, clickLinks, headless);
        results.put("directVisitResults", directResults);
        
        randomDelay(5000, 10000);
        
        Map<String, Object> googleResults = executeGoogleSearchVisitMultiKeywords(targetUrls, targetDomains, googleKeywords, scrollTimes, clickLinks, headless);
        results.put("googleSearchResults", googleResults);
        
        randomDelay(5000, 10000);
        
        Map<String, Object> bingResults = executeBingSearchVisitMultiKeywords(targetUrls, targetDomains, bingKeywords, scrollTimes, clickLinks, headless);
        results.put("bingSearchResults", bingResults);
        
        results.put("status", "COMPLETED");
        
        return results;
    }

    private void executeSingleDirectVisit(String targetUrl, int scrollTimes, int clickLinks, boolean headless, String targetLinkText) throws Exception {
        WebDriver driver = null;
        try {
            driver = createWebDriver(headless);
            
            log.info("Direct visit to: {}", targetUrl);
            driver.get(targetUrl);
            Thread.sleep(random.nextInt(3000) + 2000);
            
            googleSearchSimulationService.simulateUserBehavior(driver, scrollTimes, clickLinks, targetLinkText);
            
            String title = "";
            try {
                title = driver.getTitle();
            } catch (Exception e) {
                log.warn("Could not get page title: {}", e.getMessage());
                title = "Unknown";
            }
            log.info("DIRECT VISIT COMPLETED | url={} | title={}", targetUrl, title);
            
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception e) {
                    log.debug("Error closing driver: {}", e.getMessage());
                }
            }
        }
    }

    private void executeSingleGoogleSearchVisit(String targetUrl, String targetDomain, String searchKeyword,
                                                 int scrollTimes, int clickLinks, boolean headless, String targetLinkText) throws Exception {
        WebDriver driver = null;
        try {
            driver = createWebDriver(headless);
            
            String encodedQuery = URLEncoder.encode(searchKeyword, StandardCharsets.UTF_8);
            log.info("Google search for: {} (target domain: {})", searchKeyword, targetDomain);
            driver.get("https://www.google.com/search?q=" + encodedQuery);
            Thread.sleep(random.nextInt(3000) + 2000);
            
            googleSearchSimulationService.simulateScrolling(driver, 2);
            
            Thread.sleep(random.nextInt(2000) + 1000);
            
            driver.get(targetUrl);
            Thread.sleep(random.nextInt(3000) + 2000);
            
            googleSearchSimulationService.simulateUserBehavior(driver, scrollTimes, clickLinks, targetLinkText);
            
            String title = "";
            try {
                title = driver.getTitle();
            } catch (Exception e) {
                log.warn("Could not get page title: {}", e.getMessage());
                title = "Unknown";
            }
            log.info("GOOGLE SEARCH VISIT COMPLETED | keyword={} | url={} | title={}", searchKeyword, targetUrl, title);
            
        } catch (Exception e) {
            log.error("Error in Google search visit: {}", e.getMessage());
            throw e;
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception e) {
                    log.debug("Error closing driver: {}", e.getMessage());
                }
            }
        }
    }

    private void executeSingleBingSearchVisit(String targetUrl, String targetDomain, String searchKeyword,
                                               int scrollTimes, int clickLinks, boolean headless, String targetLinkText) throws Exception {
        WebDriver driver = null;
        try {
            driver = createWebDriver(headless);
            
            String encodedQuery = URLEncoder.encode(searchKeyword, StandardCharsets.UTF_8);
            log.info("Bing search for: {} (target domain: {})", searchKeyword, targetDomain);
            driver.get("https://www.bing.com/search?q=" + encodedQuery);
            Thread.sleep(random.nextInt(3000) + 2000);
            
            bingSearchSimulationService.simulateScrolling(driver, 2);
            
            Thread.sleep(random.nextInt(2000) + 1000);
            
            driver.get(targetUrl);
            Thread.sleep(random.nextInt(3000) + 2000);
            
            bingSearchSimulationService.simulateUserBehavior(driver, scrollTimes, clickLinks, targetLinkText);
            
            String title = "";
            try {
                title = driver.getTitle();
            } catch (Exception e) {
                log.warn("Could not get page title: {}", e.getMessage());
                title = "Unknown";
            }
            log.info("BING SEARCH VISIT COMPLETED | keyword={} | url={} | title={}", searchKeyword, targetUrl, title);
            
        } catch (Exception e) {
            log.error("Error in Bing search visit: {}", e.getMessage());
            throw e;
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception e) {
                    log.debug("Error closing driver: {}", e.getMessage());
                }
            }
        }
    }

    public Map<String, Object> executeFlexibleJobs(List<String> targetUrls, List<String> targetDomains,
                                                    List<String> googleKeywords, List<String> bingKeywords,
                                                    List<Boolean> enableDirect, List<Boolean> enableGoogle, List<Boolean> enableBing,
                                                    int scrollTimes, int clickLinks, boolean headless, List<String> targetLinkTexts) {
        log.info("Starting FLEXIBLE JOBS for {} websites", targetUrls.size());
        
        Map<String, Object> results = new HashMap<>();
        results.put("jobType", "FLEXIBLE");
        results.put("totalWebsites", targetUrls.size());
        
        int directSuccess = 0, directFail = 0;
        int googleSuccess = 0, googleFail = 0;
        int bingSuccess = 0, bingFail = 0;
        
        for (int i = 0; i < targetUrls.size(); i++) {
            String targetUrl = targetUrls.get(i);
            String targetDomain = (targetDomains != null && i < targetDomains.size()) 
                    ? targetDomains.get(i) 
                    : extractDomain(targetUrl);
            String googleKeyword = (googleKeywords != null && i < googleKeywords.size()) 
                    ? googleKeywords.get(i) 
                    : "";
            String bingKeyword = (bingKeywords != null && i < bingKeywords.size()) 
                    ? bingKeywords.get(i) 
                    : "";
            String targetLinkText = (targetLinkTexts != null && i < targetLinkTexts.size()) 
                    ? targetLinkTexts.get(i) 
                    : "";
            boolean doDirect = (enableDirect != null && i < enableDirect.size()) ? enableDirect.get(i) : true;
            boolean doGoogle = (enableGoogle != null && i < enableGoogle.size()) ? enableGoogle.get(i) : false;
            boolean doBing = (enableBing != null && i < enableBing.size()) ? enableBing.get(i) : false;
            
            if (doDirect) {
                try {
                    executeSingleDirectVisit(targetUrl, scrollTimes, clickLinks, headless, targetLinkText);
                    directSuccess++;
                    log.info("Direct visit SUCCESS for: {}", targetUrl);
                } catch (Exception e) {
                    directFail++;
                    log.error("Direct visit FAILED for {}: {}", targetUrl, e.getMessage());
                }
                randomDelay(2000, 5000);
            }
            
            if (doGoogle && !googleKeyword.isEmpty()) {
                try {
                    executeSingleGoogleSearchVisit(targetUrl, targetDomain, googleKeyword, scrollTimes, clickLinks, headless, targetLinkText);
                    googleSuccess++;
                    log.info("Google search visit SUCCESS for: {} with keyword: {}", targetUrl, googleKeyword);
                } catch (Exception e) {
                    googleFail++;
                    log.error("Google search visit FAILED for {}: {}", targetUrl, e.getMessage());
                }
                randomDelay(3000, 7000);
            }
            
            if (doBing && !bingKeyword.isEmpty()) {
                try {
                    executeSingleBingSearchVisit(targetUrl, targetDomain, bingKeyword, scrollTimes, clickLinks, headless, targetLinkText);
                    bingSuccess++;
                    log.info("Bing search visit SUCCESS for: {} with keyword: {}", targetUrl, bingKeyword);
                } catch (Exception e) {
                    bingFail++;
                    log.error("Bing search visit FAILED for {}: {}", targetUrl, e.getMessage());
                }
                randomDelay(3000, 7000);
            }
        }
        
        results.put("directVisit", Map.of("success", directSuccess, "fail", directFail));
        results.put("googleSearch", Map.of("success", googleSuccess, "fail", googleFail));
        results.put("bingSearch", Map.of("success", bingSuccess, "fail", bingFail));
        results.put("status", "COMPLETED");
        
        return results;
    }

    public Map<String, Object> startContinuousJobFlexible(String jobId, List<String> targetUrls, List<String> targetDomains,
                                                           List<String> googleKeywords, List<String> bingKeywords,
                                                           List<Boolean> enableDirect, List<Boolean> enableGoogle, List<Boolean> enableBing,
                                                           int scrollTimes, int clickLinks, boolean headless,
                                                           int delayBetweenCyclesSeconds, List<String> targetLinkTexts) {
        
        if (runningJobs.containsKey(jobId) && runningJobs.get(jobId).get()) {
            Map<String, Object> result = new HashMap<>();
            result.put("error", "Job with ID '" + jobId + "' is already running");
            result.put("status", "ALREADY_RUNNING");
            return result;
        }

        AtomicBoolean running = new AtomicBoolean(true);
        AtomicInteger iterations = new AtomicInteger(0);
        runningJobs.put(jobId, running);
        iterationCounters.put(jobId, iterations);

        log.info("Starting CONTINUOUS FLEXIBLE job '{}' for {} websites", jobId, targetUrls.size());

        executorService.submit(() -> {
            while (running.get()) {
                try {
                    int currentIteration = iterations.incrementAndGet();
                    log.info("=== CONTINUOUS FLEXIBLE JOB '{}' - ITERATION {} ===", jobId, currentIteration);

                    try {
                        executeFlexibleJobs(targetUrls, targetDomains, googleKeywords, bingKeywords,
                                enableDirect, enableGoogle, enableBing, scrollTimes, clickLinks, headless, targetLinkTexts);
                    } catch (Exception e) {
                        log.error("Error during iteration {} of continuous job '{}': {}", currentIteration, jobId, e.getMessage());
                    }

                    log.info("Iteration {} completed. Waiting {} seconds before next cycle...", 
                            currentIteration, delayBetweenCyclesSeconds);
                    
                    randomDelay(delayBetweenCyclesSeconds * 1000, delayBetweenCyclesSeconds * 1000 + 5000);

                } catch (Exception e) {
                    log.error("Unexpected error in continuous job '{}': {}", jobId, e.getMessage());
                    randomDelay(10000, 30000);
                }
            }
            log.info("Continuous flexible job '{}' stopped after {} iterations", jobId, iterations.get());
        });

        Map<String, Object> result = new HashMap<>();
        result.put("jobId", jobId);
        result.put("status", "STARTED");
        result.put("message", "Continuous flexible job started. It will run indefinitely until stopped.");
        result.put("targetUrls", targetUrls);
        result.put("delayBetweenCyclesSeconds", delayBetweenCyclesSeconds);
        return result;
    }

    public Map<String, Object> stopContinuousJob(String jobId) {
        Map<String, Object> result = new HashMap<>();
        
        AtomicBoolean running = runningJobs.get(jobId);
        if (running == null) {
            result.put("error", "Job with ID '" + jobId + "' not found");
            result.put("status", "NOT_FOUND");
            return result;
        }

        running.set(false);
        int completedIterations = iterationCounters.getOrDefault(jobId, new AtomicInteger(0)).get();
        
        result.put("jobId", jobId);
        result.put("status", "STOPPED");
        result.put("completedIterations", completedIterations);
        result.put("message", "Job stopped successfully");
        
        log.info("Continuous job '{}' stopped. Completed {} iterations.", jobId, completedIterations);
        return result;
    }

    public Map<String, Object> getJobStatus(String jobId) {
        Map<String, Object> result = new HashMap<>();
        
        AtomicBoolean running = runningJobs.get(jobId);
        if (running == null) {
            result.put("error", "Job with ID '" + jobId + "' not found");
            result.put("status", "NOT_FOUND");
            return result;
        }

        int completedIterations = iterationCounters.getOrDefault(jobId, new AtomicInteger(0)).get();
        
        result.put("jobId", jobId);
        result.put("isRunning", running.get());
        result.put("status", running.get() ? "RUNNING" : "STOPPED");
        result.put("completedIterations", completedIterations);
        
        return result;
    }

    public Map<String, Object> getAllJobsStatus() {
        Map<String, Object> result = new HashMap<>();
        
        for (String jobId : runningJobs.keySet()) {
            Map<String, Object> jobStatus = new HashMap<>();
            jobStatus.put("isRunning", runningJobs.get(jobId).get());
            jobStatus.put("completedIterations", iterationCounters.getOrDefault(jobId, new AtomicInteger(0)).get());
            result.put(jobId, jobStatus);
        }
        
        if (result.isEmpty()) {
            result.put("message", "No jobs found");
        }
        
        return result;
    }

    private void randomDelay(int minMs, int maxMs) {
        try {
            int delay = minMs + random.nextInt(maxMs - minMs + 1);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Random delay interrupted: {}", e.getMessage());
        }
    }

    private String extractDomain(String url) {
        try {
            String domain = url.replaceFirst("https?://", "").replaceFirst("www\\.", "");
            int slashIndex = domain.indexOf('/');
            if (slashIndex > 0) {
                domain = domain.substring(0, slashIndex);
            }
            return domain;
        } catch (Exception e) {
            log.warn("Error extracting domain from URL {}: {}", url, e.getMessage());
            return url;
        }
    }

    private WebDriver createWebDriver(boolean headless) {
        String userAgent = userAgentPoolService.getRandomUserAgent();
        
        ChromeOptions options = new ChromeOptions();
        if (headless) {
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
        
        return new ChromeDriver(options);
    }
}
