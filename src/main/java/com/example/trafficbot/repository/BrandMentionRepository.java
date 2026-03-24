package com.example.trafficbot.repository;

import com.example.trafficbot.entity.BrandMention;
import com.example.trafficbot.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BrandMentionRepository extends JpaRepository<BrandMention, Long> {
    List<BrandMention> findByPartner(Partner partner);
    List<BrandMention> findByPartnerAndAiSource(Partner partner, String aiSource);
    List<BrandMention> findByPartnerOrderByCheckedAtDesc(Partner partner);
    
    @Query("SELECT bm FROM BrandMention bm WHERE bm.partner = :partner AND bm.checkedAt >= :startDate ORDER BY bm.checkedAt DESC")
    List<BrandMention> findByPartnerAndDateRange(@Param("partner") Partner partner, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT bm FROM BrandMention bm WHERE bm.partner = :partner AND bm.mentionFound = true ORDER BY bm.checkedAt DESC")
    List<BrandMention> findMentionedByPartner(@Param("partner") Partner partner);
    
    @Query("SELECT COUNT(bm) FROM BrandMention bm WHERE bm.partner = :partner AND bm.mentionFound = true")
    long countMentionsByPartner(@Param("partner") Partner partner);
}
