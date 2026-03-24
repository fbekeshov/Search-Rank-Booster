package com.example.trafficbot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ai_brand_mentions")
public class BrandMention {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;
    
    @Column(name = "ai_source", nullable = false)
    private String aiSource;
    
    @Column(name = "ranking_position")
    private Integer rankingPosition;
    
    @Column(name = "mention_found")
    private Boolean mentionFound;
    
    @Column(columnDefinition = "TEXT")
    private String responseContent;
    
    @Column(name = "sources_used", columnDefinition = "TEXT")
    private String sourcesUsed;
    
    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (checkedAt == null) {
            checkedAt = LocalDateTime.now();
        }
    }
    
    public BrandMention() {}
    
    public BrandMention(Partner partner, String aiSource) {
        this.partner = partner;
        this.aiSource = aiSource;
        this.checkedAt = LocalDateTime.now();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Partner getPartner() { return partner; }
    public void setPartner(Partner partner) { this.partner = partner; }
    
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
