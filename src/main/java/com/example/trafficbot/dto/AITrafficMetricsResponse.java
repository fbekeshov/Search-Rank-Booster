package com.example.trafficbot.dto;

import java.util.List;
import java.util.Map;

public class AITrafficMetricsResponse {
    private List<Map<String, Object>> data;
    private String dateRange;
    private Long totalSessions;
    private String metricType;

    public AITrafficMetricsResponse() {}

    public AITrafficMetricsResponse(List<Map<String, Object>> data, String dateRange, Long totalSessions, String metricType) {
        this.data = data;
        this.dateRange = dateRange;
        this.totalSessions = totalSessions;
        this.metricType = metricType;
    }

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }

    public String getDateRange() {
        return dateRange;
    }

    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }

    public Long getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(Long totalSessions) {
        this.totalSessions = totalSessions;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }
}
