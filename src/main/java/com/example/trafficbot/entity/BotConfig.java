package com.example.trafficbot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bot_config")
public class BotConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_name", unique = true, nullable = false)
    private String configName;

    @Column(name = "target_url", nullable = false)
    private String targetUrl;

    @Column(name = "target_domain", nullable = false)
    private String targetDomain;

    @Column(name = "threads", nullable = false)
    private Integer threads;

    @Column(name = "delay_min", nullable = false)
    private Integer delayMin;

    @Column(name = "delay_max", nullable = false)
    private Integer delayMax;

    @Column(name = "use_google_search", nullable = false)
    private Boolean useGoogleSearch;

    @Column(name = "search_percentage", nullable = false)
    private Integer searchPercentage;

    @Column(name = "headless", nullable = false)
    private Boolean headless;

    @Column(name = "search_query")
    private String searchQuery;

    @Column(name = "scroll_times", nullable = false)
    private Integer scrollTimes;

    @Column(name = "click_links", nullable = false)
    private Integer clickLinks;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "is_completed", nullable = false, columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    @Column(name = "agent_name")
    private String agentName;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "use_bing_search", nullable = false, columnDefinition = "boolean default false")
    private Boolean useBingSearch = false;

    @Column(name = "bing_search_query")
    private String bingSearchQuery;

    @Column(name = "bing_search_percentage", nullable = false, columnDefinition = "integer default 0")
    private Integer bingSearchPercentage = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getTargetDomain() {
        return targetDomain;
    }

    public void setTargetDomain(String targetDomain) {
        this.targetDomain = targetDomain;
    }

    public Integer getThreads() {
        return threads;
    }

    public void setThreads(Integer threads) {
        this.threads = threads;
    }

    public Integer getDelayMin() {
        return delayMin;
    }

    public void setDelayMin(Integer delayMin) {
        this.delayMin = delayMin;
    }

    public Integer getDelayMax() {
        return delayMax;
    }

    public void setDelayMax(Integer delayMax) {
        this.delayMax = delayMax;
    }

    public Boolean getUseGoogleSearch() {
        return useGoogleSearch;
    }

    public void setUseGoogleSearch(Boolean useGoogleSearch) {
        this.useGoogleSearch = useGoogleSearch;
    }

    public Integer getSearchPercentage() {
        return searchPercentage;
    }

    public void setSearchPercentage(Integer searchPercentage) {
        this.searchPercentage = searchPercentage;
    }

    public Boolean getHeadless() {
        return headless;
    }

    public void setHeadless(Boolean headless) {
        this.headless = headless;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public Integer getScrollTimes() {
        return scrollTimes;
    }

    public void setScrollTimes(Integer scrollTimes) {
        this.scrollTimes = scrollTimes;
    }

    public Integer getClickLinks() {
        return clickLinks;
    }

    public void setClickLinks(Integer clickLinks) {
        this.clickLinks = clickLinks;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Boolean getUseBingSearch() {
        return useBingSearch;
    }

    public void setUseBingSearch(Boolean useBingSearch) {
        this.useBingSearch = useBingSearch;
    }

    public String getBingSearchQuery() {
        return bingSearchQuery;
    }

    public void setBingSearchQuery(String bingSearchQuery) {
        this.bingSearchQuery = bingSearchQuery;
    }

    public Integer getBingSearchPercentage() {
        return bingSearchPercentage;
    }

    public void setBingSearchPercentage(Integer bingSearchPercentage) {
        this.bingSearchPercentage = bingSearchPercentage;
    }
}
