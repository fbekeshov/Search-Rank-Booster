package com.example.trafficbot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "partner_ranking_history")
public class PartnerRankingHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;
    
    @Column(name = "ranking_position")
    private Integer rankingPosition;
    
    @Column(name = "query_prompt", columnDefinition = "TEXT")
    private String queryPrompt;
    
    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;
    
    @Column(name = "queried_at", nullable = false)
    private LocalDateTime queriedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (queriedAt == null) {
            queriedAt = LocalDateTime.now();
        }
    }
    
    public PartnerRankingHistory() {}
    
    public PartnerRankingHistory(Partner partner, String queryPrompt) {
        this.partner = partner;
        this.queryPrompt = queryPrompt;
        this.queriedAt = LocalDateTime.now();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Partner getPartner() { return partner; }
    public void setPartner(Partner partner) { this.partner = partner; }
    
    public Integer getRankingPosition() { return rankingPosition; }
    public void setRankingPosition(Integer rankingPosition) { this.rankingPosition = rankingPosition; }
    
    public String getQueryPrompt() { return queryPrompt; }
    public void setQueryPrompt(String queryPrompt) { this.queryPrompt = queryPrompt; }
    
    public String getRawResponse() { return rawResponse; }
    public void setRawResponse(String rawResponse) { this.rawResponse = rawResponse; }
    
    public LocalDateTime getQueriedAt() { return queriedAt; }
    public void setQueriedAt(LocalDateTime queriedAt) { this.queriedAt = queriedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
