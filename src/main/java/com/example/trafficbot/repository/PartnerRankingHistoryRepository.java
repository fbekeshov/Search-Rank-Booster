package com.example.trafficbot.repository;

import com.example.trafficbot.entity.Partner;
import com.example.trafficbot.entity.PartnerRankingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PartnerRankingHistoryRepository extends JpaRepository<PartnerRankingHistory, Long> {
    List<PartnerRankingHistory> findByPartnerOrderByQueriedAtDesc(Partner partner);
    
    List<PartnerRankingHistory> findByPartnerAndQueriedAtBetweenOrderByQueriedAtDesc(
            Partner partner, LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT prh FROM PartnerRankingHistory prh WHERE prh.partner = :partner AND prh.queriedAt >= :startDate ORDER BY prh.queriedAt DESC")
    List<PartnerRankingHistory> findByPartnerAndDateRange(@Param("partner") Partner partner, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT AVG(prh.rankingPosition) FROM PartnerRankingHistory prh WHERE prh.partner = :partner AND prh.rankingPosition IS NOT NULL AND prh.queriedAt >= :startDate")
    Double getAverageRankingByPartnerAndDate(@Param("partner") Partner partner, @Param("startDate") LocalDateTime startDate);
}
