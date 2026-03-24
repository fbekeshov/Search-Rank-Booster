package com.example.trafficbot.controller;

import com.example.trafficbot.dto.GA4TrafficResponse;
import com.example.trafficbot.dto.AITrafficMetricsResponse;
import com.example.trafficbot.service.GoogleAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class GoogleAnalyticsController {

    private final GoogleAnalyticsService googleAnalyticsService;

    public GoogleAnalyticsController(GoogleAnalyticsService googleAnalyticsService) {
        this.googleAnalyticsService = googleAnalyticsService;
    }

    @GetMapping("/chatgpt-traffic")
    public ResponseEntity<GA4TrafficResponse> getChatGPTTraffic(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate) {
        try {
            GA4TrafficResponse response = googleAnalyticsService.getChatGPTTraffic(
                    startDate, 
                    endDate, 
                    "chatgpt.com"
            );
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/traffic")
    public ResponseEntity<GA4TrafficResponse> getTrafficBySource(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate,
            @RequestParam(required = false) String source) {
        try {
            GA4TrafficResponse response = googleAnalyticsService.getChatGPTTraffic(
                    startDate, 
                    endDate, 
                    source
            );
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ai-referrals")
    public ResponseEntity<AITrafficMetricsResponse> getAIReferrals(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate) {
        try {
            AITrafficMetricsResponse response = googleAnalyticsService.getAIReferrals(startDate, endDate);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ai-traffic-by-source-and-page")
    public ResponseEntity<AITrafficMetricsResponse> getAITrafficBySourceAndPage(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate) {
        try {
            AITrafficMetricsResponse response = googleAnalyticsService.getAITrafficBySourceAndPage(startDate, endDate);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ai-total-sessions")
    public ResponseEntity<Map<String, Object>> getAITotalSessions(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate) {
        try {
            long totalSessions = googleAnalyticsService.getAITotalSessions(startDate, endDate);
            Map<String, Object> response = new HashMap<>();
            response.put("totalAISessions", totalSessions);
            response.put("dateRange", startDate + " to " + endDate);
            response.put("aiSources", new String[]{"chatgpt.com", "perplexity.ai", "copilot.microsoft.com", "gemini.com"});
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ai-landing-pages")
    public ResponseEntity<AITrafficMetricsResponse> getAILandingPages(
            @RequestParam(defaultValue = "30daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate,
            @RequestParam(defaultValue = "chatgpt.com") String source) {
        try {
            AITrafficMetricsResponse response = googleAnalyticsService.getAILandingPages(startDate, endDate, source);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/users-per-week")
    public ResponseEntity<AITrafficMetricsResponse> getUsersPerWeek(
            @RequestParam(defaultValue = "7daysAgo") String startDate,
            @RequestParam(defaultValue = "today") String endDate) {
        try {
            AITrafficMetricsResponse response = googleAnalyticsService.getUsersPerWeek(startDate, endDate);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
