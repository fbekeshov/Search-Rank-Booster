package com.example.trafficbot.service;

import com.example.trafficbot.entity.BrandMention;
import com.example.trafficbot.entity.Partner;
import com.example.trafficbot.repository.BrandMentionRepository;
import com.example.trafficbot.repository.PartnerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class BrandMentionAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(BrandMentionAnalysisService.class);

    private final BrandMentionRepository brandMentionRepository;
    private final PartnerRepository partnerRepository;

    private static final String[] AI_SOURCES = {"chatgpt", "perplexity", "copilot", "gemini"};

    public BrandMentionAnalysisService(BrandMentionRepository brandMentionRepository,
                                       PartnerRepository partnerRepository) {
        this.brandMentionRepository = brandMentionRepository;
        this.partnerRepository = partnerRepository;
    }

    public BrandMention analyzeBrandMention(Long partnerId, String aiSource, String responseContent, String sourcesUsed) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        BrandMention mention = new BrandMention(partner, aiSource);
        mention.setResponseContent(responseContent);
        mention.setSourcesUsed(sourcesUsed);

        boolean mentionFound = detectBrandMention(partner.getName(), responseContent);
        mention.setMentionFound(mentionFound);

        int position = extractRankingPosition(partner.getName(), responseContent);
        mention.setRankingPosition(position > 0 ? position : null);

        log.info("Brand mention analyzed for partner: {}, AI Source: {}, Found: {}, Position: {}",
                partner.getName(), aiSource, mentionFound, position);

        return brandMentionRepository.save(mention);
    }

    public Map<String, Object> getPartnerMentionStats(Long partnerId) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        List<BrandMention> allMentions = brandMentionRepository.findByPartnerOrderByCheckedAtDesc(partner);
        long totalMentions = allMentions.size();
        long mentionedCount = brandMentionRepository.countMentionsByPartner(partner);
        double mentionPercentage = totalMentions > 0 ? (mentionedCount * 100.0) / totalMentions : 0;

        Map<String, Long> mentionsBySource = allMentions.stream()
                .collect(Collectors.groupingBy(BrandMention::getAiSource, Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("partnerId", partnerId);
        stats.put("partnerName", partner.getName());
        stats.put("prompt", partner.getPrompt());
        stats.put("totalChecks", totalMentions);
        stats.put("mentionedCount", mentionedCount);
        stats.put("mentionPercentage", String.format("%.2f%%", mentionPercentage));
        stats.put("mentionsBySource", mentionsBySource);
        stats.put("lastChecked", allMentions.isEmpty() ? null : allMentions.get(0).getCheckedAt());

        return stats;
    }

    public List<Map<String, Object>> getPartnerMentionHistory(Long partnerId, int limit) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        List<BrandMention> mentions = brandMentionRepository.findByPartnerOrderByCheckedAtDesc(partner)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());

        return mentions.stream().map(this::convertToMap).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getPartnerMentionsByDateRange(Long partnerId, LocalDateTime startDate) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        List<BrandMention> mentions = brandMentionRepository.findByPartnerAndDateRange(partner, startDate);
        return mentions.stream().map(this::convertToMap).collect(Collectors.toList());
    }

    public Map<String, Object> comparePartnersByMentions(List<Long> partnerIds) {
        Map<String, Object> comparison = new HashMap<>();
        List<Map<String, Object>> partnerStats = new ArrayList<>();

        for (Long partnerId : partnerIds) {
            try {
                partnerStats.add(getPartnerMentionStats(partnerId));
            } catch (IllegalArgumentException e) {
                log.warn("Partner not found: {}", partnerId);
            }
        }

        comparison.put("partners", partnerStats);
        comparison.put("totalPartners", partnerStats.size());
        comparison.put("comparedAt", LocalDateTime.now());

        return comparison;
    }

    public Map<String, Object> getSourceAnalysis(Long partnerId) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Partner not found with id: " + partnerId));

        List<BrandMention> mentions = brandMentionRepository.findByPartner(partner);

        Map<String, Object> sourceAnalysis = new HashMap<>();
        Map<String, Integer> sourceStats = new HashMap<>();
        Map<String, Integer> sourceMentions = new HashMap<>();

        for (BrandMention mention : mentions) {
            String source = mention.getAiSource();
            sourceStats.put(source, sourceStats.getOrDefault(source, 0) + 1);

            if (mention.getMentionFound() != null && mention.getMentionFound()) {
                sourceMentions.put(source, sourceMentions.getOrDefault(source, 0) + 1);
            }
        }

        sourceAnalysis.put("partnerId", partnerId);
        sourceAnalysis.put("partnerName", partner.getName());
        sourceAnalysis.put("totalChecks", mentions.size());
        sourceAnalysis.put("sourceStats", sourceStats);
        sourceAnalysis.put("sourceMentions", sourceMentions);

        return sourceAnalysis;
    }

    private boolean detectBrandMention(String brandName, String responseContent) {
        if (responseContent == null || responseContent.isEmpty()) {
            return false;
        }

        String lowerContent = responseContent.toLowerCase();
        String lowerBrand = brandName.toLowerCase();

        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(lowerBrand) + "\\b");
        return pattern.matcher(lowerContent).find();
    }

    private int extractRankingPosition(String brandName, String responseContent) {
        if (responseContent == null || responseContent.isEmpty()) {
            return -1;
        }

        String[] lines = responseContent.split("\n");
        int position = 0;

        for (String line : lines) {
            position++;
            if (line.toLowerCase().contains(brandName.toLowerCase())) {
                return position;
            }
        }

        return -1;
    }

    private Map<String, Object> convertToMap(BrandMention mention) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", mention.getId());
        map.put("aiSource", mention.getAiSource());
        map.put("mentionFound", mention.getMentionFound());
        map.put("rankingPosition", mention.getRankingPosition());
        map.put("sourcesUsed", mention.getSourcesUsed());
        map.put("checkedAt", mention.getCheckedAt());
        map.put("createdAt", mention.getCreatedAt());
        return map;
    }
}
