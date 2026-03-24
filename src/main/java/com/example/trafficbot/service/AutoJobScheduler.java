package com.example.trafficbot.service;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.entity.JobExecution;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.repository.JobExecutionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AutoJobScheduler {

    private static final Logger log = LoggerFactory.getLogger(AutoJobScheduler.class);
    
    private final BotConfigRepository botConfigRepository;
    private final JobExecutionRepository jobExecutionRepository;
    private final SeleniumVisitService seleniumVisitService;
    private volatile boolean enabled = false;
    private final List<Long> scheduledConfigIds = Collections.synchronizedList(new ArrayList<>());
    private final Set<Long> runningConfigIds = ConcurrentHashMap.newKeySet();
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public AutoJobScheduler(BotConfigRepository botConfigRepository,
                           JobExecutionRepository jobExecutionRepository,
                           SeleniumVisitService seleniumVisitService) {
        this.botConfigRepository = botConfigRepository;
        this.jobExecutionRepository = jobExecutionRepository;
        this.seleniumVisitService = seleniumVisitService;
    }

    @Scheduled(fixedRate = 60000)
    public void runScheduledJobs() {
        if (!enabled || scheduledConfigIds.isEmpty()) {
            return;
        }

        List<Long> configsToRun = new ArrayList<>(scheduledConfigIds);
        
        for (Long configId : configsToRun) {
            if (runningConfigIds.contains(configId)) {
                log.warn("Config {} still running from previous cycle, skipping", configId);
                continue;
            }

            BotConfig config = botConfigRepository.findById(configId).orElse(null);
            if (config == null) {
                log.warn("Config {} not found, removing from schedule", configId);
                scheduledConfigIds.remove(configId);
                if (scheduledConfigIds.isEmpty()) {
                    enabled = false;
                }
                continue;
            }

            runningConfigIds.add(configId);
            
            executorService.submit(() -> {
                JobExecution execution = new JobExecution();
                execution.setConfigId(config.getId());
                execution.setConfigName(config.getConfigName());
                execution.setTargetUrl(config.getTargetUrl());
                execution.setStatus("RUNNING");
                execution.setStartedAt(LocalDateTime.now());
                execution.setViaGoogleSearch(config.getUseGoogleSearch());
                execution.setUserAgent(config.getUserAgent());
                
                execution = jobExecutionRepository.save(execution);
                
                try {
                    log.info("[STARTED] Job #{} for: {} -> {}", 
                            execution.getId(),
                            config.getConfigName(), 
                            config.getTargetUrl());

                    seleniumVisitService.visitWithConfig(config);
                    
                    execution.setStatus("SUCCESS");
                    execution.setCompletedAt(LocalDateTime.now());
                    execution.setDurationSeconds(ChronoUnit.SECONDS.between(execution.getStartedAt(), execution.getCompletedAt()));
                    jobExecutionRepository.save(execution);
                    
                    log.info("[COMPLETED] Job #{} for: {} ({}s)", 
                            execution.getId(),
                            config.getConfigName(),
                            execution.getDurationSeconds());
                    
                } catch (Exception e) {
                    execution.setStatus("FAILED");
                    execution.setCompletedAt(LocalDateTime.now());
                    execution.setDurationSeconds(ChronoUnit.SECONDS.between(execution.getStartedAt(), execution.getCompletedAt()));
                    execution.setErrorMessage(e.getMessage());
                    jobExecutionRepository.save(execution);
                    
                    log.error("[FAILED] Job #{} for {}: {}", 
                            execution.getId(),
                            config.getConfigName(), 
                            e.getMessage(), e);
                } finally {
                    runningConfigIds.remove(configId);
                }
            });
        }
    }

    public void addConfig(Long configId) {
        if (!scheduledConfigIds.contains(configId)) {
            scheduledConfigIds.add(configId);
            enabled = true;
            log.info("Added config {} to scheduler. Total: {}", configId, scheduledConfigIds.size());
        }
    }

    public void removeConfig(Long configId) {
        scheduledConfigIds.remove(configId);
        if (scheduledConfigIds.isEmpty()) {
            enabled = false;
        }
        log.info("Removed config {} from scheduler. Remaining: {}", configId, scheduledConfigIds.size());
    }

    public void stopAll() {
        enabled = false;
        scheduledConfigIds.clear();
        log.info("Stopped all scheduled jobs");
    }

    public boolean isEnabled() {
        return enabled;
    }

    public List<Long> getScheduledConfigIds() {
        return new ArrayList<>(scheduledConfigIds);
    }

    public Set<Long> getRunningConfigIds() {
        return new HashSet<>(runningConfigIds);
    }

    public boolean isConfigRunning(Long configId) {
        return runningConfigIds.contains(configId);
    }
}
