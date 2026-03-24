package com.example.trafficbot.controller;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.service.BotConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/config")
public class BotConfigController {

    private final BotConfigRepository botConfigRepository;
    private final BotConfigService botConfigService;

    public BotConfigController(BotConfigRepository botConfigRepository, BotConfigService botConfigService) {
        this.botConfigRepository = botConfigRepository;
        this.botConfigService = botConfigService;
    }

    @GetMapping
    public List<BotConfig> getAllConfigs() {
        return botConfigRepository.findAll();
    }

    @GetMapping("/active")
    public ResponseEntity<BotConfig> getActiveConfig() {
        return botConfigRepository.findByActiveTrue()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BotConfig> getConfig(@PathVariable Long id) {
        return botConfigRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public BotConfig createConfig(@RequestBody BotConfig config) {
        config.setActive(false);
        return botConfigRepository.save(config);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BotConfig> updateConfig(@PathVariable Long id, @RequestBody BotConfig updatedConfig) {
        return botConfigRepository.findById(id)
                .map(config -> {
                    config.setConfigName(updatedConfig.getConfigName());
                    config.setTargetUrl(updatedConfig.getTargetUrl());
                    config.setTargetDomain(updatedConfig.getTargetDomain());
                    config.setThreads(updatedConfig.getThreads());
                    config.setDelayMin(updatedConfig.getDelayMin());
                    config.setDelayMax(updatedConfig.getDelayMax());
                    config.setUseGoogleSearch(updatedConfig.getUseGoogleSearch());
                    config.setSearchPercentage(updatedConfig.getSearchPercentage());
                    config.setHeadless(updatedConfig.getHeadless());
                    config.setSearchQuery(updatedConfig.getSearchQuery());
                    config.setScrollTimes(updatedConfig.getScrollTimes());
                    config.setClickLinks(updatedConfig.getClickLinks());
                    config.setIsCompleted(updatedConfig.getIsCompleted());
                    config.setAgentName(updatedConfig.getAgentName());
                    config.setUserAgent(updatedConfig.getUserAgent());
                    config.setIpAddress(updatedConfig.getIpAddress());
                    config.setUseBingSearch(updatedConfig.getUseBingSearch());
                    config.setBingSearchQuery(updatedConfig.getBingSearchQuery());
                    config.setBingSearchPercentage(updatedConfig.getBingSearchPercentage());
                    return ResponseEntity.ok(botConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<BotConfig> activateConfig(@PathVariable Long id) {
        return botConfigRepository.findById(id)
                .map(config -> {
                    botConfigRepository.findAll().forEach(c -> {
                        c.setActive(false);
                        botConfigRepository.save(c);
                    });
                    
                    config.setActive(true);
                    BotConfig saved = botConfigRepository.save(config);
                    
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<BotConfig> markAsCompleted(@PathVariable Long id) {
        return botConfigRepository.findById(id)
                .map(config -> {
                    config.setIsCompleted(true);
                    return ResponseEntity.ok(botConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConfig(@PathVariable Long id) {
        return botConfigRepository.findById(id)
                .map(config -> {
                    if (config.getActive()) {
                        return ResponseEntity.badRequest().<Void>build();
                    }
                    botConfigRepository.delete(config);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
