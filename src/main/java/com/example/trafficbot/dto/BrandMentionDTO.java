package com.example.trafficbot.dto;

import java.time.LocalDateTime;

public class BrandMentionDTO {
    private Long id;
    private Long partnerId;
    private String partnerName;
    private String aiSource;
    private Integer rankingPosition;
    private Boolean mentionFound;
    private String responseContent;
    private String sourcesUsed;
    private LocalDateTime checkedAt;
    private LocalDateTime createdAt;

    public BrandMentionDTO() {}

    public BrandMentionDTO(Long id, Long partnerId, String partnerName, String aiSource,
                           Integer rankingPosition, Boolean mentionFound, String sourcesUsed,
                           LocalDateTime checkedAt, LocalDateTime createdAt) {
        this.id = id;
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.aiSource = aiSource;
        this.rankingPosition = rankingPosition;
        this.mentionFound = mentionFound;
        this.sourcesUsed = sourcesUsed;
        this.checkedAt = checkedAt;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPartnerId() { return partnerId; }
    public void setPartnerId(Long partnerId) { this.partnerId = partnerId; }

    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }

    public String getAiSource() { return aiSource; }
    public void setAiSource(String aiSource) { this.aiSource = aiSource; }

    public Integer getRankingPosition() { return rankingPosition; }
    public void setRankingPosition(Integer rankingPosition) { this.rankingPosition = rankingPosition; }

    public Boolean getMentionFound() { return mentionFound; }
    public void setMentionFound(Boolean mentionFound) { this.mentionFound = mentionFound; }

    public String getResponseContent() { return responseContent; }
    public void setResponseContent(String responseContent) { this.responseContent = responseContent; }

    public String getSourcesUsed() { return sourcesUsed; }
    public void setSourcesUsed(String sourcesUsed) { this.sourcesUsed = sourcesUsed; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
