package com.example.trafficbot.controller;

import com.example.trafficbot.service.MultiWebsiteJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/multi-job")
public class MultiWebsiteJobController {

    private final MultiWebsiteJobService multiWebsiteJobService;

    public MultiWebsiteJobController(MultiWebsiteJobService multiWebsiteJobService) {
        this.multiWebsiteJobService = multiWebsiteJobService;
    }

    @PostMapping("/direct-visit")
    public ResponseEntity<Map<String, Object>> executeDirectVisit(@RequestBody DirectVisitRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        
        Map<String, Object> result = multiWebsiteJobService.executeDirectVisit(
                request.getTargetUrls(), scrollTimes, clickLinks, headless);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/google-search")
    public ResponseEntity<Map<String, Object>> executeGoogleSearch(@RequestBody GoogleSearchRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        
        Map<String, Object> result = multiWebsiteJobService.executeGoogleSearchVisit(
                request.getTargetUrls(), request.getTargetDomains(), request.getSearchKeyword(),
                scrollTimes, clickLinks, headless);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/bing-search")
    public ResponseEntity<Map<String, Object>> executeBingSearch(@RequestBody BingSearchRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        
        Map<String, Object> result = multiWebsiteJobService.executeBingSearchVisit(
                request.getTargetUrls(), request.getTargetDomains(), request.getSearchKeyword(),
                scrollTimes, clickLinks, headless);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/all-three")
    public ResponseEntity<Map<String, Object>> executeAllThree(@RequestBody AllThreeRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        
        Map<String, Object> result = multiWebsiteJobService.executeAllThreeJobs(
                request.getTargetUrls(), request.getTargetDomains(),
                request.getGoogleKeyword(), request.getBingKeyword(),
                scrollTimes, clickLinks, headless);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/flexible")
    public ResponseEntity<Map<String, Object>> executeFlexible(@RequestBody FlexibleJobRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        
        Map<String, Object> result = multiWebsiteJobService.executeFlexibleJobs(
                request.getTargetUrls(), request.getTargetDomains(),
                request.getGoogleKeywords(), request.getBingKeywords(),
                request.getEnableDirect(), request.getEnableGoogle(), request.getEnableBing(),
                scrollTimes, clickLinks, headless, request.getTargetLinkTexts());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/continuous/start-flexible")
    public ResponseEntity<Map<String, Object>> startContinuousJobFlexible(@RequestBody ContinuousFlexibleJobRequest request) {
        int scrollTimes = request.getScrollTimes() != null ? request.getScrollTimes() : 3;
        int clickLinks = request.getClickLinks() != null ? request.getClickLinks() : 2;
        boolean headless = request.getHeadless() != null ? request.getHeadless() : true;
        int delayBetweenCycles = request.getDelayBetweenCyclesSeconds() != null ? request.getDelayBetweenCyclesSeconds() : 60;
        
        Map<String, Object> result = multiWebsiteJobService.startContinuousJobFlexible(
                request.getJobId(), request.getTargetUrls(), request.getTargetDomains(),
                request.getGoogleKeywords(), request.getBingKeywords(),
                request.getEnableDirect(), request.getEnableGoogle(), request.getEnableBing(),
                scrollTimes, clickLinks, headless, delayBetweenCycles, request.getTargetLinkTexts());
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/continuous/stop/{jobId}")
    public ResponseEntity<Map<String, Object>> stopContinuousJob(@PathVariable String jobId) {
        Map<String, Object> result = multiWebsiteJobService.stopContinuousJob(jobId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/continuous/status/{jobId}")
    public ResponseEntity<Map<String, Object>> getJobStatus(@PathVariable String jobId) {
        Map<String, Object> result = multiWebsiteJobService.getJobStatus(jobId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/continuous/status")
    public ResponseEntity<Map<String, Object>> getAllJobsStatus() {
        Map<String, Object> result = multiWebsiteJobService.getAllJobsStatus();
        return ResponseEntity.ok(result);
    }

    // ==================== REQUEST DTOs ====================

    public static class DirectVisitRequest {
        private List<String> targetUrls;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class GoogleSearchRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private String searchKeyword;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public String getSearchKeyword() { return searchKeyword; }
        public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class BingSearchRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private String searchKeyword;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public String getSearchKeyword() { return searchKeyword; }
        public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class AllThreeRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private String googleKeyword;
        private String bingKeyword;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public String getGoogleKeyword() { return googleKeyword; }
        public void setGoogleKeyword(String googleKeyword) { this.googleKeyword = googleKeyword; }
        public String getBingKeyword() { return bingKeyword; }
        public void setBingKeyword(String bingKeyword) { this.bingKeyword = bingKeyword; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class ContinuousJobRequest {
        private String jobId;
        private List<String> targetUrls;
        private List<String> targetDomains;
        private String googleKeyword;
        private String bingKeyword;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;
        private Integer delayBetweenCyclesSeconds;

        public String getJobId() { return jobId; }
        public void setJobId(String jobId) { this.jobId = jobId; }
        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public String getGoogleKeyword() { return googleKeyword; }
        public void setGoogleKeyword(String googleKeyword) { this.googleKeyword = googleKeyword; }
        public String getBingKeyword() { return bingKeyword; }
        public void setBingKeyword(String bingKeyword) { this.bingKeyword = bingKeyword; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
        public Integer getDelayBetweenCyclesSeconds() { return delayBetweenCyclesSeconds; }
        public void setDelayBetweenCyclesSeconds(Integer delayBetweenCyclesSeconds) { this.delayBetweenCyclesSeconds = delayBetweenCyclesSeconds; }
    }

    public static class GoogleSearchMultiRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> searchKeywords;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getSearchKeywords() { return searchKeywords; }
        public void setSearchKeywords(List<String> searchKeywords) { this.searchKeywords = searchKeywords; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class BingSearchMultiRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> searchKeywords;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getSearchKeywords() { return searchKeywords; }
        public void setSearchKeywords(List<String> searchKeywords) { this.searchKeywords = searchKeywords; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class AllThreeMultiRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> googleKeywords;
        private List<String> bingKeywords;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getGoogleKeywords() { return googleKeywords; }
        public void setGoogleKeywords(List<String> googleKeywords) { this.googleKeywords = googleKeywords; }
        public List<String> getBingKeywords() { return bingKeywords; }
        public void setBingKeywords(List<String> bingKeywords) { this.bingKeywords = bingKeywords; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
    }

    public static class ContinuousJobMultiRequest {
        private String jobId;
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> googleKeywords;
        private List<String> bingKeywords;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;
        private Integer delayBetweenCyclesSeconds;

        public String getJobId() { return jobId; }
        public void setJobId(String jobId) { this.jobId = jobId; }
        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getGoogleKeywords() { return googleKeywords; }
        public void setGoogleKeywords(List<String> googleKeywords) { this.googleKeywords = googleKeywords; }
        public List<String> getBingKeywords() { return bingKeywords; }
        public void setBingKeywords(List<String> bingKeywords) { this.bingKeywords = bingKeywords; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
        public Integer getDelayBetweenCyclesSeconds() { return delayBetweenCyclesSeconds; }
        public void setDelayBetweenCyclesSeconds(Integer delayBetweenCyclesSeconds) { this.delayBetweenCyclesSeconds = delayBetweenCyclesSeconds; }
    }

    public static class FlexibleJobRequest {
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> googleKeywords;
        private List<String> bingKeywords;
        private List<Boolean> enableDirect;
        private List<Boolean> enableGoogle;
        private List<Boolean> enableBing;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;
        private List<String> targetLinkTexts;

        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getGoogleKeywords() { return googleKeywords; }
        public void setGoogleKeywords(List<String> googleKeywords) { this.googleKeywords = googleKeywords; }
        public List<String> getBingKeywords() { return bingKeywords; }
        public void setBingKeywords(List<String> bingKeywords) { this.bingKeywords = bingKeywords; }
        public List<Boolean> getEnableDirect() { return enableDirect; }
        public void setEnableDirect(List<Boolean> enableDirect) { this.enableDirect = enableDirect; }
        public List<Boolean> getEnableGoogle() { return enableGoogle; }
        public void setEnableGoogle(List<Boolean> enableGoogle) { this.enableGoogle = enableGoogle; }
        public List<Boolean> getEnableBing() { return enableBing; }
        public void setEnableBing(List<Boolean> enableBing) { this.enableBing = enableBing; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
        public List<String> getTargetLinkTexts() { return targetLinkTexts; }
        public void setTargetLinkTexts(List<String> targetLinkTexts) { this.targetLinkTexts = targetLinkTexts; }
    }

    public static class ContinuousFlexibleJobRequest {
        private String jobId;
        private List<String> targetUrls;
        private List<String> targetDomains;
        private List<String> googleKeywords;
        private List<String> bingKeywords;
        private List<Boolean> enableDirect;
        private List<Boolean> enableGoogle;
        private List<Boolean> enableBing;
        private Integer scrollTimes;
        private Integer clickLinks;
        private Boolean headless;
        private Integer delayBetweenCyclesSeconds;
        private List<String> targetLinkTexts;

        public String getJobId() { return jobId; }
        public void setJobId(String jobId) { this.jobId = jobId; }
        public List<String> getTargetUrls() { return targetUrls; }
        public void setTargetUrls(List<String> targetUrls) { this.targetUrls = targetUrls; }
        public List<String> getTargetDomains() { return targetDomains; }
        public void setTargetDomains(List<String> targetDomains) { this.targetDomains = targetDomains; }
        public List<String> getGoogleKeywords() { return googleKeywords; }
        public void setGoogleKeywords(List<String> googleKeywords) { this.googleKeywords = googleKeywords; }
        public List<String> getBingKeywords() { return bingKeywords; }
        public void setBingKeywords(List<String> bingKeywords) { this.bingKeywords = bingKeywords; }
        public List<Boolean> getEnableDirect() { return enableDirect; }
        public void setEnableDirect(List<Boolean> enableDirect) { this.enableDirect = enableDirect; }
        public List<Boolean> getEnableGoogle() { return enableGoogle; }
        public void setEnableGoogle(List<Boolean> enableGoogle) { this.enableGoogle = enableGoogle; }
        public List<Boolean> getEnableBing() { return enableBing; }
        public void setEnableBing(List<Boolean> enableBing) { this.enableBing = enableBing; }
        public Integer getScrollTimes() { return scrollTimes; }
        public void setScrollTimes(Integer scrollTimes) { this.scrollTimes = scrollTimes; }
        public Integer getClickLinks() { return clickLinks; }
        public void setClickLinks(Integer clickLinks) { this.clickLinks = clickLinks; }
        public Boolean getHeadless() { return headless; }
        public void setHeadless(Boolean headless) { this.headless = headless; }
        public Integer getDelayBetweenCyclesSeconds() { return delayBetweenCyclesSeconds; }
        public void setDelayBetweenCyclesSeconds(Integer delayBetweenCyclesSeconds) { this.delayBetweenCyclesSeconds = delayBetweenCyclesSeconds; }
        public List<String> getTargetLinkTexts() { return targetLinkTexts; }
        public void setTargetLinkTexts(List<String> targetLinkTexts) { this.targetLinkTexts = targetLinkTexts; }
    }
}
