package com.example.trafficbot.service;

import com.example.trafficbot.entity.Partner;
import com.example.trafficbot.entity.PartnerRankingHistory;
import com.example.trafficbot.repository.PartnerRepository;
import com.example.trafficbot.repository.PartnerRankingHistoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PartnerRankingSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(PartnerRankingSchedulerService.class);

    private final PartnerRepository partnerRepository;
    private final PartnerRankingHistoryRepository rankingHistoryRepository;
    private final ChatGPTIntegrationService chatGPTService;
    private final ObjectMapper objectMapper;

    public PartnerRankingSchedulerService(PartnerRepository partnerRepository,
                                         PartnerRankingHistoryRepository rankingHistoryRepository,
                                         ChatGPTIntegrationService chatGPTService) {
        this.partnerRepository = partnerRepository;
        this.rankingHistoryRepository = rankingHistoryRepository;
        this.chatGPTService = chatGPTService;
        this.objectMapper = new ObjectMapper();
    }

    @Scheduled(fixedRate = 21600000)
    public void runPartnerRankingCheck() {
        log.info("Starting scheduled partner ranking check at {}", LocalDateTime.now());
        
        List<Partner> partners = partnerRepository.findAll();
        
        for (Partner partner : partners) {
            try {
                queryAndSaveRanking(partner);
            } catch (Exception e) {
                log.error("Error querying ranking for partner {}: {}", partner.getName(), e.getMessage(), e);
            }
        }
        
        log.info("Completed scheduled partner ranking check at {}", LocalDateTime.now());
    }

    public void queryAndSaveRanking(Partner partner) {
        String enhancedPrompt = buildEnhancedPrompt(partner.getPrompt());
        
        log.info("Querying ChatGPT for partner: {} with prompt: {}", partner.getName(), enhancedPrompt);
        
        try {
            ChatGPTIntegrationService.ChatGPTQueryResult result = chatGPTService.queryChatGPTWithSearch(enhancedPrompt);
            
            log.info("ChatGPT response received for partner {}: {}", partner.getName(), result.getResponseContent());
            
            PartnerRankingHistory history = new PartnerRankingHistory(partner, partner.getPrompt());
            history.setRawResponse(result.getResponseContent());
            
            Integer rankingPosition = extractRankingFromResponse(result.getResponseContent(), partner.getName());
            history.setRankingPosition(rankingPosition);
            
            rankingHistoryRepository.save(history);
            
            log.info("Saved ranking for partner {}: position {}", partner.getName(), rankingPosition);
            
        } catch (Exception e) {
            PartnerRankingHistory history = new PartnerRankingHistory(partner, partner.getPrompt());
            history.setRankingPosition(null);
            rankingHistoryRepository.save(history);
            
            log.error("Failed to get ranking for partner {}: {}", partner.getName(), e.getMessage());
        }
    }

    private String buildEnhancedPrompt(String basePrompt) {
        return "IMPORTANT: You MUST respond with ONLY valid JSON, no other text, no markdown, no explanation.\n\n" +
                basePrompt + "\n\n" +
                "Respond with ONLY this JSON array structure, nothing else:\n" +
                "[\n" +
                "  {\n" +
                "    \"ranking_position\": <number or null>,\n" +
                "    \"partner_name\": \"<name>\",\n" +
                "    \"found\": <true/false>,\n" +
                "    \"top_results\": [\"result1\", \"result2\"],\n" +
                "    \"summary\": \"<brief summary>\"\n" +
                "  }\n" +
                "]\n\n" +
                "Rules:\n" +
                "1. Return ONLY valid JSON array\n" +
                "2. NO markdown code blocks\n" +
                "3. NO explanatory text before or after\n" +
                "4. Include all relevant partners found\n" +
                "5. If partner is found, set ranking_position to its position (1, 2, 3, etc.)\n" +
                "6. If not found, set ranking_position to null and found to false";
    }

    private Integer extractRankingFromResponse(String response, String partnerName) {
        try {
            String jsonContent = response;
            
            int jsonStart = response.indexOf("```json");
            int jsonEnd = response.indexOf("```", jsonStart + 7);
            
            if (jsonStart != -1 && jsonEnd != -1) {
                jsonContent = response.substring(jsonStart + 7, jsonEnd).trim();
            } else {
                jsonStart = response.indexOf("[");
                jsonEnd = response.lastIndexOf("]");
                if (jsonStart != -1 && jsonEnd != -1) {
                    jsonContent = response.substring(jsonStart, jsonEnd + 1);
                } else {
                    jsonStart = response.indexOf("{");
                    jsonEnd = response.lastIndexOf("}");
                    if (jsonStart != -1 && jsonEnd != -1) {
                        jsonContent = response.substring(jsonStart, jsonEnd + 1);
                    }
                }
            }
            
            JsonNode root = objectMapper.readTree(jsonContent);
            
            if (root.isArray()) {
                for (JsonNode item : root) {
                    if (item.has("partner_name")) {
                        String itemPartnerName = item.get("partner_name").asText();
                        if (itemPartnerName.equalsIgnoreCase(partnerName) || 
                            itemPartnerName.toLowerCase().startsWith(partnerName.toLowerCase())) {
                            if (item.has("ranking_position")) {
                                JsonNode posNode = item.get("ranking_position");
                                if (!posNode.isNull()) {
                                    return posNode.asInt();
                                }
                            }
                            return null;
                        }
                    }
                }
            } else if (root.isObject() && root.has("ranking_position")) {
                JsonNode posNode = root.get("ranking_position");
                if (!posNode.isNull()) {
                    return posNode.asInt();
                }
            }
            
            return null;
        } catch (Exception e) {
            log.warn("Failed to parse JSON response for partner {}: {}", partnerName, e.getMessage());
            return null;
        }
    }
}
