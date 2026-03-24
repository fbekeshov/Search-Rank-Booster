package com.example.trafficbot.controller;

import com.example.trafficbot.entity.BrandMention;
import com.example.trafficbot.entity.Partner;
import com.example.trafficbot.repository.BrandMentionRepository;
import com.example.trafficbot.repository.PartnerRepository;
import com.example.trafficbot.service.BrandMentionAnalysisService;
import com.example.trafficbot.service.ChatGPTIntegrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/brand-mentions")
public class BrandMentionController {

    private final BrandMentionAnalysisService brandMentionAnalysisService;
    private final PartnerRepository partnerRepository;
    private final BrandMentionRepository brandMentionRepository;
    private final ChatGPTIntegrationService chatGPTIntegrationService;

    public BrandMentionController(BrandMentionAnalysisService brandMentionAnalysisService,
                                  PartnerRepository partnerRepository,
                                  BrandMentionRepository brandMentionRepository,
                                  ChatGPTIntegrationService chatGPTIntegrationService) {
        this.brandMentionAnalysisService = brandMentionAnalysisService;
        this.partnerRepository = partnerRepository;
        this.brandMentionRepository = brandMentionRepository;
        this.chatGPTIntegrationService = chatGPTIntegrationService;
    }

    @PostMapping("/partners")
    public ResponseEntity<Map<String, Object>> createPartner(@RequestBody CreatePartnerRequest request) {
        if (partnerRepository.existsByName(request.getName())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Partner with name '" + request.getName() + "' already exists"
            ));
        }

        Partner partner = new Partner(request.getName(), request.getPrompt());
        Partner saved = partnerRepository.save(partner);

        Map<String, Object> response = new HashMap<>();
        response.put("id", saved.getId());
        response.put("name", saved.getName());
        response.put("prompt", saved.getPrompt());
        response.put("createdAt", saved.getCreatedAt());
        response.put("message", "Partner created successfully");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/partners")
    public ResponseEntity<List<Partner>> getAllPartners() {
        return ResponseEntity.ok(partnerRepository.findAll());
    }

    @GetMapping("/partners/{partnerId}")
    public ResponseEntity<Partner> getPartner(@PathVariable Long partnerId) {
        return partnerRepository.findById(partnerId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{partnerId}/analyze")
    public ResponseEntity<Map<String, Object>> analyzeBrandMention(
            @PathVariable Long partnerId,
            @RequestBody AnalyzeMentionRequest request) {
        try {
            BrandMention mention = brandMentionAnalysisService.analyzeBrandMention(
                    partnerId,
                    request.getAiSource(),
                    request.getResponseContent(),
                    request.getSourcesUsed()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("id", mention.getId());
            response.put("partnerId", partnerId);
            response.put("aiSource", mention.getAiSource());
            response.put("mentionFound", mention.getMentionFound());
            response.put("rankingPosition", mention.getRankingPosition());
            response.put("checkedAt", mention.getCheckedAt());
            response.put("message", "Brand mention analyzed successfully");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{partnerId}/query-chatgpt")
    public ResponseEntity<Map<String, Object>> queryChatGPTAndAnalyze(
            @PathVariable Long partnerId,
            @RequestBody QueryChatGPTRequest request) {
        try {
            Partner partner = partnerRepository.findById(partnerId)
                    .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

            ChatGPTIntegrationService.ChatGPTQueryResult gptResult = chatGPTIntegrationService.queryChatGPTWithSearch(request.getPrompt());

            BrandMention mention = brandMentionAnalysisService.analyzeBrandMention(
                    partnerId,
                    "chatgpt",
                    gptResult.getResponseContent(),
                    gptResult.getSourcesUsed()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("id", mention.getId());
            response.put("partnerId", partnerId);
            response.put("partnerName", partner.getName());
            response.put("aiSource", "chatgpt");
            response.put("model", gptResult.getModel());
            response.put("prompt", request.getPrompt());
            response.put("responseContent", gptResult.getResponseContent());
            response.put("sourcesUsed", gptResult.getSourcesUsed());
            response.put("mentionFound", mention.getMentionFound());
            response.put("rankingPosition", mention.getRankingPosition());
            response.put("checkedAt", mention.getCheckedAt());
            response.put("message", "ChatGPT query completed and analyzed successfully");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "ChatGPT query failed: " + e.getMessage()));
        }
    }

    @GetMapping("/{partnerId}/stats")
    public ResponseEntity<Map<String, Object>> getPartnerStats(@PathVariable Long partnerId) {
        try {
            Map<String, Object> stats = brandMentionAnalysisService.getPartnerMentionStats(partnerId);
            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{partnerId}/history")
    public ResponseEntity<Map<String, Object>> getPartnerHistory(
            @PathVariable Long partnerId,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<Map<String, Object>> history = brandMentionAnalysisService.getPartnerMentionHistory(partnerId, limit);
            Map<String, Object> response = new HashMap<>();
            response.put("partnerId", partnerId);
            response.put("totalRecords", history.size());
            response.put("history", history);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{partnerId}/date-range")
    public ResponseEntity<Map<String, Object>> getPartnerByDateRange(
            @PathVariable Long partnerId,
            @RequestParam String startDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            List<Map<String, Object>> mentions = brandMentionAnalysisService.getPartnerMentionsByDateRange(partnerId, start);
            Map<String, Object> response = new HashMap<>();
            response.put("partnerId", partnerId);
            response.put("startDate", startDate);
            response.put("totalRecords", mentions.size());
            response.put("mentions", mentions);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{partnerId}/source-analysis")
    public ResponseEntity<Map<String, Object>> getSourceAnalysis(@PathVariable Long partnerId) {
        try {
            Map<String, Object> analysis = brandMentionAnalysisService.getSourceAnalysis(partnerId);
            return ResponseEntity.ok(analysis);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/compare")
    public ResponseEntity<Map<String, Object>> comparePartners(@RequestBody ComparePartnersRequest request) {
        try {
            Map<String, Object> comparison = brandMentionAnalysisService.comparePartnersByMentions(request.getPartnerIds());
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{partnerId}")
    public ResponseEntity<Map<String, Object>> deletePartner(@PathVariable Long partnerId) {
        if (!partnerRepository.existsById(partnerId)) {
            return ResponseEntity.notFound().build();
        }
        partnerRepository.deleteById(partnerId);
        return ResponseEntity.ok(Map.of("message", "Partner deleted successfully"));
    }

    @PutMapping("/{partnerId}")
    public ResponseEntity<Map<String, Object>> updatePartner(
            @PathVariable Long partnerId,
            @RequestBody UpdatePartnerRequest request) {
        return partnerRepository.findById(partnerId)
                .map(partner -> {
                    if (request.getName() != null) {
                        partner.setName(request.getName());
                    }
                    if (request.getPrompt() != null) {
                        partner.setPrompt(request.getPrompt());
                    }
                    Partner updated = partnerRepository.save(partner);
                    Map<String, Object> response = new HashMap<>();
                    response.put("id", updated.getId());
                    response.put("name", updated.getName());
                    response.put("prompt", updated.getPrompt());
                    response.put("updatedAt", updated.getUpdatedAt());
                    response.put("message", "Partner updated successfully");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ==================== REQUEST DTOs ====================

    public static class CreatePartnerRequest {
        private String name;
        private String prompt;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
    }

    public static class UpdatePartnerRequest {
        private String name;
        private String prompt;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
    }

    public static class AnalyzeMentionRequest {
        private String aiSource;
        private String responseContent;
        private String sourcesUsed;

        public String getAiSource() { return aiSource; }
        public void setAiSource(String aiSource) { this.aiSource = aiSource; }
        public String getResponseContent() { return responseContent; }
        public void setResponseContent(String responseContent) { this.responseContent = responseContent; }
        public String getSourcesUsed() { return sourcesUsed; }
        public void setSourcesUsed(String sourcesUsed) { this.sourcesUsed = sourcesUsed; }
    }

    public static class ComparePartnersRequest {
        private List<Long> partnerIds;

        public List<Long> getPartnerIds() { return partnerIds; }
        public void setPartnerIds(List<Long> partnerIds) { this.partnerIds = partnerIds; }
    }

    public static class QueryChatGPTRequest {
        private String prompt;

        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
    }
}
