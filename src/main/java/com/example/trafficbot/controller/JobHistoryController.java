package com.example.trafficbot.controller;

import com.example.trafficbot.entity.JobExecution;
import com.example.trafficbot.repository.JobExecutionRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobHistoryController {

    private final JobExecutionRepository jobExecutionRepository;

    public JobHistoryController(JobExecutionRepository jobExecutionRepository) {
        this.jobExecutionRepository = jobExecutionRepository;
    }

    @GetMapping("/history")
    public ResponseEntity<List<JobExecution>> getRecentHistory() {
        return ResponseEntity.ok(jobExecutionRepository.findTop100ByOrderByStartedAtDesc());
    }

    @GetMapping("/history/config/{configId}")
    public ResponseEntity<List<JobExecution>> getHistoryByConfig(@PathVariable Long configId) {
        return ResponseEntity.ok(jobExecutionRepository.findByConfigIdOrderByStartedAtDesc(configId));
    }

    @GetMapping("/history/status/{status}")
    public ResponseEntity<List<JobExecution>> getHistoryByStatus(@PathVariable String status) {
        return ResponseEntity.ok(jobExecutionRepository.findByStatusOrderByStartedAtDesc(status.toUpperCase()));
    }

    @GetMapping("/history/range")
    public ResponseEntity<List<JobExecution>> getHistoryByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(jobExecutionRepository.findByStartedAtBetweenOrderByStartedAtDesc(start, end));
    }

    @GetMapping("/stats/config/{configId}")
    public ResponseEntity<Map<String, Object>> getConfigStats(@PathVariable Long configId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("configId", configId);
        stats.put("totalSuccess", jobExecutionRepository.countSuccessfulJobsByConfigId(configId));
        stats.put("totalFailed", jobExecutionRepository.countFailedJobsByConfigId(configId));
        
        List<JobExecution> recent = jobExecutionRepository.findByConfigIdOrderByStartedAtDesc(configId);
        if (!recent.isEmpty()) {
            stats.put("lastExecution", recent.get(0));
            
            double avgDuration = recent.stream()
                    .filter(je -> je.getDurationSeconds() != null)
                    .mapToLong(JobExecution::getDurationSeconds)
                    .average()
                    .orElse(0);
            stats.put("avgDurationSeconds", avgDuration);
        }
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/stats/overall")
    public ResponseEntity<Map<String, Object>> getOverallStats() {
        List<JobExecution> all = jobExecutionRepository.findAll();
        
        long totalSuccess = all.stream().filter(je -> "SUCCESS".equals(je.getStatus())).count();
        long totalFailed = all.stream().filter(je -> "FAILED".equals(je.getStatus())).count();
        long totalRunning = all.stream().filter(je -> "RUNNING".equals(je.getStatus())).count();
        
        double avgDuration = all.stream()
                .filter(je -> je.getDurationSeconds() != null)
                .mapToLong(JobExecution::getDurationSeconds)
                .average()
                .orElse(0);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalExecutions", all.size());
        stats.put("totalSuccess", totalSuccess);
        stats.put("totalFailed", totalFailed);
        stats.put("totalRunning", totalRunning);
        stats.put("avgDurationSeconds", Math.round(avgDuration));
        stats.put("successRate", all.isEmpty() ? 0 : Math.round((totalSuccess * 100.0) / (totalSuccess + totalFailed)));
        
        return ResponseEntity.ok(stats);
    }
}
