package com.example.trafficbot.service;

import com.example.trafficbot.entity.Partner;
import com.example.trafficbot.entity.PartnerRankingHistory;
import com.example.trafficbot.repository.PartnerRepository;
import com.example.trafficbot.repository.PartnerRankingHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PartnerRankingReportService {

    private static final Logger log = LoggerFactory.getLogger(PartnerRankingReportService.class);

    private final PartnerRepository partnerRepository;
    private final PartnerRankingHistoryRepository rankingHistoryRepository;

    public PartnerRankingReportService(PartnerRepository partnerRepository,
                                      PartnerRankingHistoryRepository rankingHistoryRepository) {
        this.partnerRepository = partnerRepository;
        this.rankingHistoryRepository = rankingHistoryRepository;
    }

    public Map<String, Object> getDailyReport(LocalDateTime date) {
        LocalDateTime startOfDay = date.truncatedTo(ChronoUnit.DAYS);
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        return generateReport(startOfDay, endOfDay, "Daily");
    }

    public Map<String, Object> getWeeklyReport(LocalDateTime date) {
        LocalDateTime startOfWeek = date.truncatedTo(ChronoUnit.DAYS).minusDays(date.getDayOfWeek().getValue() - 1);
        LocalDateTime endOfWeek = startOfWeek.plusDays(7);

        return generateReport(startOfWeek, endOfWeek, "Weekly");
    }

    public Map<String, Object> getMonthlyReport(LocalDateTime date) {
        LocalDateTime startOfMonth = date.truncatedTo(ChronoUnit.DAYS).withDayOfMonth(1);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

        return generateReport(startOfMonth, endOfMonth, "Monthly");
    }

    public Map<String, Object> getPartnerRankingTrend(Long partnerId, int days) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<PartnerRankingHistory> history = rankingHistoryRepository.findByPartnerAndDateRange(partner, startDate);

        Map<String, Object> trend = new HashMap<>();
        trend.put("partnerId", partnerId);
        trend.put("partnerName", partner.getName());
        trend.put("days", days);
        trend.put("totalQueries", history.size());

        List<Map<String, Object>> rankings = history.stream()
                .map(h -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("queriedAt", h.getQueriedAt());
                    map.put("rankingPosition", h.getRankingPosition() != null ? h.getRankingPosition() : "N/A");
                    return map;
                })
                .collect(Collectors.toList());

        trend.put("rankings", rankings);

        Double avgRanking = history.stream()
                .filter(h -> h.getRankingPosition() != null)
                .mapToInt(PartnerRankingHistory::getRankingPosition)
                .average()
                .orElse(0.0);

        trend.put("averageRanking", String.format("%.2f", avgRanking));

        Integer bestRanking = history.stream()
                .filter(h -> h.getRankingPosition() != null)
                .map(PartnerRankingHistory::getRankingPosition)
                .min(Integer::compareTo)
                .orElse(null);

        trend.put("bestRanking", bestRanking);

        Integer worstRanking = history.stream()
                .filter(h -> h.getRankingPosition() != null)
                .map(PartnerRankingHistory::getRankingPosition)
                .max(Integer::compareTo)
                .orElse(null);

        trend.put("worstRanking", worstRanking);

        return trend;
    }

    private Map<String, Object> generateReport(LocalDateTime startDate, LocalDateTime endDate, String reportType) {
        List<Partner> partners = partnerRepository.findAll();
        List<Map<String, Object>> partnerStats = new ArrayList<>();

        for (Partner partner : partners) {
            List<PartnerRankingHistory> history = rankingHistoryRepository
                    .findByPartnerAndQueriedAtBetweenOrderByQueriedAtDesc(partner, startDate, endDate);

            if (!history.isEmpty()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("partnerId", partner.getId());
                stats.put("partnerName", partner.getName());
                stats.put("totalQueries", history.size());

                Double avgRanking = history.stream()
                        .filter(h -> h.getRankingPosition() != null)
                        .mapToInt(PartnerRankingHistory::getRankingPosition)
                        .average()
                        .orElse(0.0);

                stats.put("averageRanking", String.format("%.2f", avgRanking));

                Integer bestRanking = history.stream()
                        .filter(h -> h.getRankingPosition() != null)
                        .map(PartnerRankingHistory::getRankingPosition)
                        .min(Integer::compareTo)
                        .orElse(null);

                stats.put("bestRanking", bestRanking);

                Integer worstRanking = history.stream()
                        .filter(h -> h.getRankingPosition() != null)
                        .map(PartnerRankingHistory::getRankingPosition)
                        .max(Integer::compareTo)
                        .orElse(null);

                stats.put("worstRanking", worstRanking);

                long notFoundCount = history.stream()
                        .filter(h -> h.getRankingPosition() == null)
                        .count();

                stats.put("notFoundCount", notFoundCount);
                stats.put("foundCount", history.size() - notFoundCount);

                partnerStats.add(stats);
            }
        }

        Map<String, Object> report = new HashMap<>();
        report.put("reportType", reportType);
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("generatedAt", LocalDateTime.now());
        report.put("totalPartners", partnerStats.size());
        report.put("partners", partnerStats);

        return report;
    }
}
