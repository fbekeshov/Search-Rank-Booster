package com.example.trafficbot.service;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
@DependsOn("dataInitializer")
public class BotConfigService {

    private static final Logger log = LoggerFactory.getLogger(BotConfigService.class);
    
    private final BotConfigRepository botConfigRepository;
    private final AtomicReference<BotConfig> currentConfig = new AtomicReference<>();

    public BotConfigService(BotConfigRepository botConfigRepository) {
        this.botConfigRepository = botConfigRepository;
    }

    @PostConstruct
    public void init() {
        try {
            loadConfig();
        } catch (Exception e) {
            log.warn("Could not load configuration during initialization: {}. Will retry later.", e.getMessage());
        }
    }

    // @Scheduled(fixedRate = 10000)
    // public void reloadConfig() {
    //     loadConfig();
    // }

    private void loadConfig() {
        try {
            BotConfig config = botConfigRepository.findByActiveTrue()
                    .orElseThrow(() -> new RuntimeException("No active bot configuration found in database"));
            
            currentConfig.set(config);
            log.info("Loaded bot configuration: {} (threads={}, delay={}-{}s, search={}%)", 
                    config.getConfigName(), 
                    config.getThreads(),
                    config.getDelayMin(),
                    config.getDelayMax(),
                    config.getSearchPercentage());
        } catch (Exception e) {
            log.error("Failed to load bot configuration from database: {}", e.getMessage());
            if (currentConfig.get() == null) {
                throw new RuntimeException("No bot configuration available", e);
            }
        }
    }

    public BotConfig getCurrentConfig() {
        BotConfig config = currentConfig.get();
        if (config == null) {
            throw new RuntimeException("Bot configuration not loaded");
        }
        return config;
    }

    public String getTargetUrl() {
        return getCurrentConfig().getTargetUrl();
    }

    public String getTargetDomain() {
        return getCurrentConfig().getTargetDomain();
    }

    public int getThreads() {
        return getCurrentConfig().getThreads();
    }

    public int getDelayMin() {
        return getCurrentConfig().getDelayMin();
    }

    public int getDelayMax() {
        return getCurrentConfig().getDelayMax();
    }

    public boolean isUseGoogleSearch() {
        return getCurrentConfig().getUseGoogleSearch();
    }

    public int getSearchPercentage() {
        return getCurrentConfig().getSearchPercentage();
    }

    public boolean isHeadless() {
        return getCurrentConfig().getHeadless();
    }

    public String getSearchQuery() {
        return getCurrentConfig().getSearchQuery();
    }

    public int getScrollTimes() {
        return getCurrentConfig().getScrollTimes();
    }

    public int getClickLinks() {
        return getCurrentConfig().getClickLinks();
    }

    public boolean isCompleted() {
        return getCurrentConfig().getIsCompleted();
    }

    public String getAgentName() {
        return getCurrentConfig().getAgentName();
    }

    public String getUserAgent() {
        return getCurrentConfig().getUserAgent();
    }

    public String getIpAddress() {
        return getCurrentConfig().getIpAddress();
    }

    public boolean isUseBingSearch() {
        return getCurrentConfig().getUseBingSearch();
    }

    public String getBingSearchQuery() {
        return getCurrentConfig().getBingSearchQuery();
    }

    public int getBingSearchPercentage() {
        return getCurrentConfig().getBingSearchPercentage();
    }
}
