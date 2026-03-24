package com.example.trafficbot.dto;

import java.util.List;

public class GA4TrafficResponse {
    private List<PageTraffic> data;
    private String dateRange;
    private Long totalSessions;

    public static class PageTraffic {
        private String pagePath;
        private Long sessions;

        public PageTraffic() {}

        public PageTraffic(String pagePath, Long sessions) {
            this.pagePath = pagePath;
            this.sessions = sessions;
        }

        public String getPagePath() {
            return pagePath;
        }

        public void setPagePath(String pagePath) {
            this.pagePath = pagePath;
        }

        public Long getSessions() {
            return sessions;
        }

        public void setSessions(Long sessions) {
            this.sessions = sessions;
        }
    }

    public GA4TrafficResponse() {}

    public GA4TrafficResponse(List<PageTraffic> data, String dateRange, Long totalSessions) {
        this.data = data;
        this.dateRange = dateRange;
        this.totalSessions = totalSessions;
    }

    public List<PageTraffic> getData() {
        return data;
    }

    public void setData(List<PageTraffic> data) {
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
}
