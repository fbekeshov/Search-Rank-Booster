package com.example.trafficbot.controller;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.service.IpAddressPoolService;
import com.example.trafficbot.service.UserAgentPoolService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simple-config")
public class SimpleConfigController {

    private final BotConfigRepository botConfigRepository;
    private final UserAgentPoolService userAgentPoolService;
    private final IpAddressPoolService ipAddressPoolService;

    public SimpleConfigController(BotConfigRepository botConfigRepository, 
                                 UserAgentPoolService userAgentPoolService,
                                 IpAddressPoolService ipAddressPoolService) {
        this.botConfigRepository = botConfigRepository;
        this.userAgentPoolService = userAgentPoolService;
        this.ipAddressPoolService = ipAddressPoolService;
    }

    @PostMapping("/create")
    public ResponseEntity<BotConfig> createSimpleConfig(@RequestBody SimpleConfigRequest request) {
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
        
        config.setUserAgent(userAgentPoolService.getRandomUserAgent());
        config.setIpAddress(ipAddressPoolService.getRandomIpAddress());
        
        config.setActive(false);
        config.setIsCompleted(false);
        
        BotConfig saved = botConfigRepository.save(config);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/user-agents")
    public ResponseEntity<List<String>> getAllUserAgents() {
        return ResponseEntity.ok(userAgentPoolService.getAllUserAgents());
    }

    @GetMapping("/ip-addresses")
    public ResponseEntity<List<String>> getAllIpAddresses() {
        return ResponseEntity.ok(ipAddressPoolService.getAllIpAddresses());
    }

    @GetMapping("/incomplete")
    public ResponseEntity<List<BotConfig>> getIncompleteConfigs() {
        List<BotConfig> configs = botConfigRepository.findAll().stream()
                .filter(config -> !config.getIsCompleted())
                .toList();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/by-agent/{agentName}")
    public ResponseEntity<List<BotConfig>> getConfigsByAgent(@PathVariable String agentName) {
        List<BotConfig> configs = botConfigRepository.findAll().stream()
                .filter(config -> agentName.equals(config.getAgentName()))
                .toList();
        return ResponseEntity.ok(configs);
    }

    @PostMapping("/{id}/assign-random-ua-ip")
    public ResponseEntity<BotConfig> assignRandomUserAgentAndIp(@PathVariable Long id) {
        return botConfigRepository.findById(id)
                .map(config -> {
                    config.setUserAgent(userAgentPoolService.getRandomUserAgent());
                    config.setIpAddress(ipAddressPoolService.getRandomIpAddress());
                    return ResponseEntity.ok(botConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    public static class SimpleConfigRequest {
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
    }
}
