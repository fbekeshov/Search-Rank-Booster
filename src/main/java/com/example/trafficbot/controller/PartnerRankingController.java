package com.example.trafficbot.controller;

import com.example.trafficbot.service.PartnerRankingReportService;
import com.example.trafficbot.service.PartnerRankingSchedulerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/partner-rankings")
public class PartnerRankingController {

    private final PartnerRankingSchedulerService schedulerService;
    private final PartnerRankingReportService reportService;

    public PartnerRankingController(PartnerRankingSchedulerService schedulerService,
                                   PartnerRankingReportService reportService) {
        this.schedulerService = schedulerService;
        this.reportService = reportService;
    }

    @PostMapping("/run-check")
    public ResponseEntity<Map<String, Object>> runRankingCheck() {
        try {
            schedulerService.runPartnerRankingCheck();
            return ResponseEntity.ok(Map.of(
                    "message", "Partner ranking check started",
                    "timestamp", LocalDateTime.now()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to run ranking check: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/daily-report")
    public ResponseEntity<Map<String, Object>> getDailyReport(
            @RequestParam(required = false) String date) {
        try {
            LocalDateTime reportDate = date != null ? LocalDateTime.parse(date) : LocalDateTime.now();
            Map<String, Object> report = reportService.getDailyReport(reportDate);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to generate daily report: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/weekly-report")
    public ResponseEntity<Map<String, Object>> getWeeklyReport(
            @RequestParam(required = false) String date) {
        try {
            LocalDateTime reportDate = date != null ? LocalDateTime.parse(date) : LocalDateTime.now();
            Map<String, Object> report = reportService.getWeeklyReport(reportDate);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to generate weekly report: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/monthly-report")
    public ResponseEntity<Map<String, Object>> getMonthlyReport(
            @RequestParam(required = false) String date) {
        try {
            LocalDateTime reportDate = date != null ? LocalDateTime.parse(date) : LocalDateTime.now();
            Map<String, Object> report = reportService.getMonthlyReport(reportDate);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to generate monthly report: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/{partnerId}/trend")
    public ResponseEntity<Map<String, Object>> getPartnerTrend(
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "30") int days) {
        try {
            Map<String, Object> trend = reportService.getPartnerRankingTrend(partnerId, days);
            return ResponseEntity.ok(trend);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Failed to generate trend report: " + e.getMessage()
            ));
        }
    }
}
