package com.example.trafficbot.controller;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.service.AutoJobScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scheduler")
public class JobSchedulerController {

    private final AutoJobScheduler autoJobScheduler;
    private final BotConfigRepository botConfigRepository;

    public JobSchedulerController(AutoJobScheduler autoJobScheduler, 
                                 BotConfigRepository botConfigRepository) {
        this.autoJobScheduler = autoJobScheduler;
        this.botConfigRepository = botConfigRepository;
    }

    @PostMapping("/add/{configId}")
    public ResponseEntity<Map<String, Object>> addJob(@PathVariable Long configId) {
        BotConfig config = botConfigRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("Config not found: " + configId));
        
        autoJobScheduler.addConfig(configId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Config added to scheduler");
        response.put("configId", configId);
        response.put("configName", config.getConfigName());
        response.put("targetUrl", config.getTargetUrl());
        response.put("totalConfigs", autoJobScheduler.getScheduledConfigIds().size());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/remove/{configId}")
    public ResponseEntity<Map<String, Object>> removeJob(@PathVariable Long configId) {
        autoJobScheduler.removeConfig(configId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Config removed from scheduler");
        response.put("configId", configId);
        response.put("remainingConfigs", autoJobScheduler.getScheduledConfigIds().size());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stopAll() {
        autoJobScheduler.stopAll();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "All scheduled jobs stopped");
        response.put("enabled", false);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("enabled", autoJobScheduler.isEnabled());
        response.put("totalConfigs", autoJobScheduler.getScheduledConfigIds().size());
        response.put("runningConfigs", autoJobScheduler.getRunningConfigIds().size());
        
        List<Map<String, Object>> configs = autoJobScheduler.getScheduledConfigIds().stream()
                .map(id -> botConfigRepository.findById(id).orElse(null))
                .filter(config -> config != null)
                .map(config -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("id", config.getId());
                    info.put("configName", config.getConfigName());
                    info.put("targetUrl", config.getTargetUrl());
                    info.put("useGoogleSearch", config.getUseGoogleSearch());
                    info.put("searchPercentage", config.getSearchPercentage());
                    info.put("isRunning", autoJobScheduler.isConfigRunning(config.getId()));
                    return info;
                })
                .collect(Collectors.toList());
        
        response.put("configs", configs);
        
        return ResponseEntity.ok(response);
    }
}
