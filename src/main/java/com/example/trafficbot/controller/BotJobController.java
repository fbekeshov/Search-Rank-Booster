package com.example.trafficbot.controller;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.service.BotJobService;
import com.example.trafficbot.service.IpAddressPoolService;
import com.example.trafficbot.service.UserAgentPoolService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/job")
public class BotJobController {

    private final BotConfigRepository botConfigRepository;
    private final UserAgentPoolService userAgentPoolService;
    private final IpAddressPoolService ipAddressPoolService;
    private final BotJobService botJobService;

    public BotJobController(BotConfigRepository botConfigRepository,
                           UserAgentPoolService userAgentPoolService,
                           IpAddressPoolService ipAddressPoolService,
                           BotJobService botJobService) {
        this.botConfigRepository = botConfigRepository;
        this.userAgentPoolService = userAgentPoolService;
        this.ipAddressPoolService = ipAddressPoolService;
        this.botJobService = botJobService;
    }

    @PostMapping("/create")
    public ResponseEntity<BotConfig> createConfig(@RequestBody CreateConfigRequest request) {
        BotConfig config = new BotConfig();
        
        config.setConfigName(request.getConfigName());
        config.setTargetUrl(request.getTargetUrl());
        config.setTargetDomain(request.getTargetDomain());
        config.setAgentName(request.getAgentName());
        
        config.setThreads(request.getThreads() != null ? request.getThreads() : 1);
        config.setDelayMin(request.getDelayMin() != null ? request.getDelayMin() : 30);
        config.setDelayMax(request.getDelayMax() != null ? request.getDelayMax() : 60);
        config.setUseGoogleSearch(request.getUseGoogleSearch() != null ? request.getUseGoogleSearch() : true);
        config.setSearchPercentage(request.getSearchPercentage() != null ? request.getSearchPercentage() : 30);
        config.setHeadless(request.getHeadless() != null ? request.getHeadless() : true);
        config.setSearchQuery(request.getSearchQuery());
        config.setScrollTimes(request.getScrollTimes() != null ? request.getScrollTimes() : 3);
        config.setClickLinks(request.getClickLinks() != null ? request.getClickLinks() : 2);
        
        config.setUseBingSearch(request.getUseBingSearch() != null ? request.getUseBingSearch() : false);
        config.setBingSearchQuery(request.getBingSearchQuery());
        config.setBingSearchPercentage(request.getBingSearchPercentage() != null ? request.getBingSearchPercentage() : 0);
        
        config.setUserAgent(userAgentPoolService.getRandomUserAgent());
        config.setIpAddress(ipAddressPoolService.getRandomIpAddress());
        
        config.setActive(false);
        config.setIsCompleted(false);
        
        BotConfig saved = botConfigRepository.save(config);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/launch/{configId}")
    public ResponseEntity<Map<String, Object>> launchBot(@PathVariable Long configId) {
        BotConfig config = botConfigRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("Config not found with id: " + configId));
        
        botJobService.executeJob(config);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bot job completed successfully");
        response.put("configId", configId);
        response.put("configName", config.getConfigName());
        response.put("agentName", config.getAgentName());
        response.put("isCompleted", config.getIsCompleted());
        
        return ResponseEntity.ok(response);
    }

    public static class CreateConfigRequest {
        private String configName;
        private String targetUrl;
        private String targetDomain;
        private String agentName;
        private Integer threads;
        private Integer delayMin;
        private Integer delayMax;
        private Boolean useGoogleSearch;
        private Integer searchPercentage;
        private Boolean headless;
        private String searchQuery;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean useBingSearch;
        private String bingSearchQuery;
        private Integer bingSearchPercentage;

        public String getConfigName() {
            return configName;
        }

        public void setConfigName(String configName) {
            this.configName = configName;
        }

        public String getTargetUrl() {
            return targetUrl;
        }

        public void setTargetUrl(String targetUrl) {
            this.targetUrl = targetUrl;
        }

        public String getTargetDomain() {
            return targetDomain;
        }

        public void setTargetDomain(String targetDomain) {
            this.targetDomain = targetDomain;
        }

        public String getAgentName() {
            return agentName;
        }

        public void setAgentName(String agentName) {
            this.agentName = agentName;
        }

        public Integer getThreads() {
            return threads;
        }

        public void setThreads(Integer threads) {
            this.threads = threads;
        }

        public Integer getDelayMin() {
            return delayMin;
        }

        public void setDelayMin(Integer delayMin) {
            this.delayMin = delayMin;
        }

        public Integer getDelayMax() {
            return delayMax;
        }

        public void setDelayMax(Integer delayMax) {
            this.delayMax = delayMax;
        }

        public Boolean getUseGoogleSearch() {
            return useGoogleSearch;
        }

        public void setUseGoogleSearch(Boolean useGoogleSearch) {
            this.useGoogleSearch = useGoogleSearch;
        }

        public Integer getSearchPercentage() {
            return searchPercentage;
        }

        public void setSearchPercentage(Integer searchPercentage) {
            this.searchPercentage = searchPercentage;
        }

        public Boolean getHeadless() {
            return headless;
        }

        public void setHeadless(Boolean headless) {
            this.headless = headless;
        }

        public String getSearchQuery() {
            return searchQuery;
        }

        public void setSearchQuery(String searchQuery) {
            this.searchQuery = searchQuery;
        }

        public Integer getScrollTimes() {
            return scrollTimes;
        }

        public void setScrollTimes(Integer scrollTimes) {
            this.scrollTimes = scrollTimes;
        }

        public Integer getClickLinks() {
            return clickLinks;
        }

        public void setClickLinks(Integer clickLinks) {
            this.clickLinks = clickLinks;
        }

        public Boolean getUseBingSearch() {
            return useBingSearch;
        }

        public void setUseBingSearch(Boolean useBingSearch) {
            this.useBingSearch = useBingSearch;
        }

        public String getBingSearchQuery() {
            return bingSearchQuery;
        }

        public void setBingSearchQuery(String bingSearchQuery) {
            this.bingSearchQuery = bingSearchQuery;
        }

        public Integer getBingSearchPercentage() {
            return bingSearchPercentage;
        }

        public void setBingSearchPercentage(Integer bingSearchPercentage) {
            this.bingSearchPercentage = bingSearchPercentage;
        }
    }
}
