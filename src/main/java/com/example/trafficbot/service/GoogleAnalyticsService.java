package com.example.trafficbot.service;

import com.example.trafficbot.dto.GA4TrafficResponse;
import com.example.trafficbot.dto.AITrafficMetricsResponse;
import com.google.analytics.data.v1beta.*;
import com.google.auth.oauth2.GoogleCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class GoogleAnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(GoogleAnalyticsService.class);

    @Value("${google.analytics.property-id}")
    private String propertyId;

    private final TokenRefreshService tokenRefreshService;

    private static final String[] AI_SOURCES = {"chatgpt.com", "perplexity.ai", "copilot.microsoft.com", "gemini.com"};

    public GoogleAnalyticsService(TokenRefreshService tokenRefreshService) {
        this.tokenRefreshService = tokenRefreshService;
    }

    public GA4TrafficResponse getChatGPTTraffic(String startDate, String endDate, String sourceFilter) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            
            RunReportRequest request = buildReportRequest(startDate, endDate, sourceFilter);
            RunReportResponse response = analyticsData.runReport(request);

            return parseResponse(response, startDate, endDate);
        }
    }

    public AITrafficMetricsResponse getAIReferrals(String startDate, String endDate) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            RunReportRequest.Builder requestBuilder = RunReportRequest.newBuilder()
                    .setProperty("properties/" + propertyId)
                    .addDateRanges(DateRange.newBuilder()
                            .setStartDate(startDate)
                            .setEndDate(endDate))
                    .addDimensions(Dimension.newBuilder().setName("sessionSource"))
                    .addMetrics(Metric.newBuilder().setName("sessions"));

            FilterExpression filterExpression = buildAISourceFilter();
            requestBuilder.setDimensionFilter(filterExpression);

            RunReportResponse response = analyticsData.runReport(requestBuilder.build());
            return parseAIReferralsResponse(response, startDate, endDate);
        }
    }

    public AITrafficMetricsResponse getAITrafficBySourceAndPage(String startDate, String endDate) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            RunReportRequest request = RunReportRequest.newBuilder()
                    .setProperty("properties/" + propertyId)
                    .addDateRanges(DateRange.newBuilder()
                            .setStartDate(startDate)
                            .setEndDate(endDate))
                    .addDimensions(Dimension.newBuilder().setName("sessionSource"))
                    .addDimensions(Dimension.newBuilder().setName("pagePath"))
                    .addMetrics(Metric.newBuilder().setName("sessions"))
                    .build();

            RunReportResponse response = analyticsData.runReport(request);
            return parseAITrafficBySourceAndPageResponse(response, startDate, endDate);
        }
    }

    public long getAITotalSessions(String startDate, String endDate) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            RunReportRequest.Builder requestBuilder = RunReportRequest.newBuilder()
                    .setProperty("properties/" + propertyId)
                    .addDateRanges(DateRange.newBuilder()
                            .setStartDate(startDate)
                            .setEndDate(endDate))
                    .addMetrics(Metric.newBuilder().setName("sessions"));

            FilterExpression filterExpression = buildAISourceFilter();
            requestBuilder.setDimensionFilter(filterExpression);

            RunReportResponse response = analyticsData.runReport(requestBuilder.build());
            
            long totalSessions = 0;
            for (Row row : response.getRowsList()) {
                totalSessions += Long.parseLong(row.getMetricValues(0).getValue());
            }
            return totalSessions;
        }
    }

    public AITrafficMetricsResponse getAILandingPages(String startDate, String endDate, String source) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            RunReportRequest.Builder requestBuilder = RunReportRequest.newBuilder()
                    .setProperty("properties/" + propertyId)
                    .addDateRanges(DateRange.newBuilder()
                            .setStartDate(startDate)
                            .setEndDate(endDate))
                    .addDimensions(Dimension.newBuilder().setName("pagePath"))
                    .addMetrics(Metric.newBuilder().setName("sessions"));

            FilterExpression filterExpression = FilterExpression.newBuilder()
                    .setFilter(Filter.newBuilder()
                            .setFieldName("sessionSource")
                            .setStringFilter(Filter.StringFilter.newBuilder()
                                    .setMatchType(Filter.StringFilter.MatchType.CONTAINS)
                                    .setValue(source)))
                    .build();
            requestBuilder.setDimensionFilter(filterExpression);

            RunReportResponse response = analyticsData.runReport(requestBuilder.build());
            return parseAILandingPagesResponse(response, startDate, endDate, source);
        }
    }

    public AITrafficMetricsResponse getUsersPerWeek(String startDate, String endDate) throws IOException {
        try (BetaAnalyticsDataClient analyticsData = createAnalyticsClient()) {
            RunReportRequest request = RunReportRequest.newBuilder()
                    .setProperty("properties/" + propertyId)
                    .addDateRanges(DateRange.newBuilder()
                            .setStartDate(startDate)
                            .setEndDate(endDate))
                    .addDimensions(Dimension.newBuilder().setName("date"))
                    .addMetrics(Metric.newBuilder().setName("sessions"))
                    .addMetrics(Metric.newBuilder().setName("totalUsers"))
                    .build();

            RunReportResponse response = analyticsData.runReport(request);
            return parseUsersPerWeekResponse(response, startDate, endDate);
        }
    }

    private BetaAnalyticsDataClient createAnalyticsClient() throws IOException {
        GoogleCredentials credentials = tokenRefreshService.getCredentials();

        BetaAnalyticsDataSettings settings = BetaAnalyticsDataSettings.newBuilder()
                .setCredentialsProvider(() -> credentials)
                .build();

        return BetaAnalyticsDataClient.create(settings);
    }

    private RunReportRequest buildReportRequest(String startDate, String endDate, String sourceFilter) {
        RunReportRequest.Builder requestBuilder = RunReportRequest.newBuilder()
                .setProperty("properties/" + propertyId)
                .addDateRanges(DateRange.newBuilder()
                        .setStartDate(startDate)
                        .setEndDate(endDate))
                .addDimensions(Dimension.newBuilder().setName("pagePath"))
                .addMetrics(Metric.newBuilder().setName("sessions"));

        if (sourceFilter != null && !sourceFilter.isEmpty()) {
            FilterExpression filterExpression = FilterExpression.newBuilder()
                    .setFilter(Filter.newBuilder()
                            .setFieldName("sessionSource")
                            .setStringFilter(Filter.StringFilter.newBuilder()
                                    .setMatchType(Filter.StringFilter.MatchType.CONTAINS)
                                    .setValue(sourceFilter)))
                    .build();
            requestBuilder.setDimensionFilter(filterExpression);
        }

        return requestBuilder.build();
    }

    private FilterExpression buildAISourceFilter() {
        Filter.InListFilter.Builder inListBuilder = Filter.InListFilter.newBuilder();
        for (String source : AI_SOURCES) {
            inListBuilder.addValues(source);
        }

        return FilterExpression.newBuilder()
                .setFilter(Filter.newBuilder()
                        .setFieldName("sessionSource")
                        .setInListFilter(inListBuilder.build()))
                .build();
    }

    private GA4TrafficResponse parseResponse(RunReportResponse response, String startDate, String endDate) {
        List<GA4TrafficResponse.PageTraffic> pageTrafficList = new ArrayList<>();
        long totalSessions = 0;

        for (Row row : response.getRowsList()) {
            String pagePath = row.getDimensionValues(0).getValue();
            long sessions = Long.parseLong(row.getMetricValues(0).getValue());
            
            pageTrafficList.add(new GA4TrafficResponse.PageTraffic(pagePath, sessions));
            totalSessions += sessions;
        }

        String dateRange = startDate + " to " + endDate;
        return new GA4TrafficResponse(pageTrafficList, dateRange, totalSessions);
    }

    private AITrafficMetricsResponse parseAIReferralsResponse(RunReportResponse response, String startDate, String endDate) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        long totalSessions = 0;

        for (Row row : response.getRowsList()) {
            Map<String, Object> rowData = new HashMap<>();
            rowData.put("source", row.getDimensionValues(0).getValue());
            long sessions = Long.parseLong(row.getMetricValues(0).getValue());
            rowData.put("sessions", sessions);
            dataList.add(rowData);
            totalSessions += sessions;
        }

        return new AITrafficMetricsResponse(dataList, startDate + " to " + endDate, totalSessions, "AI_REFERRALS");
    }

    private AITrafficMetricsResponse parseAITrafficBySourceAndPageResponse(RunReportResponse response, String startDate, String endDate) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        long totalSessions = 0;

        for (Row row : response.getRowsList()) {
            Map<String, Object> rowData = new HashMap<>();
            rowData.put("source", row.getDimensionValues(0).getValue());
            rowData.put("pagePath", row.getDimensionValues(1).getValue());
            long sessions = Long.parseLong(row.getMetricValues(0).getValue());
            rowData.put("sessions", sessions);
            dataList.add(rowData);
            totalSessions += sessions;
        }

        return new AITrafficMetricsResponse(dataList, startDate + " to " + endDate, totalSessions, "AI_TRAFFIC_BY_SOURCE_AND_PAGE");
    }

    private AITrafficMetricsResponse parseAILandingPagesResponse(RunReportResponse response, String startDate, String endDate, String source) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        long totalSessions = 0;

        for (Row row : response.getRowsList()) {
            Map<String, Object> rowData = new HashMap<>();
            rowData.put("pagePath", row.getDimensionValues(0).getValue());
            long sessions = Long.parseLong(row.getMetricValues(0).getValue());
            rowData.put("sessions", sessions);
            dataList.add(rowData);
            totalSessions += sessions;
        }

        return new AITrafficMetricsResponse(dataList, startDate + " to " + endDate, totalSessions, "AI_LANDING_PAGES_FROM_" + source.toUpperCase());
    }

    private AITrafficMetricsResponse parseUsersPerWeekResponse(RunReportResponse response, String startDate, String endDate) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        long totalSessions = 0;
        long totalUsers = 0;

        for (Row row : response.getRowsList()) {
            Map<String, Object> rowData = new HashMap<>();
            rowData.put("date", row.getDimensionValues(0).getValue());
            long sessions = Long.parseLong(row.getMetricValues(0).getValue());
            long users = Long.parseLong(row.getMetricValues(1).getValue());
            rowData.put("sessions", sessions);
            rowData.put("totalUsers", users);
            dataList.add(rowData);
            totalSessions += sessions;
            totalUsers += users;
        }

        AITrafficMetricsResponse response2 = new AITrafficMetricsResponse(dataList, startDate + " to " + endDate, totalSessions, "USERS_PER_WEEK");
        return response2;
    }
}
