package com.example.trafficbot.repository;

import com.example.trafficbot.entity.JobExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {
    
    List<JobExecution> findByConfigIdOrderByStartedAtDesc(Long configId);
    
    List<JobExecution> findByStatusOrderByStartedAtDesc(String status);
    
    List<JobExecution> findTop100ByOrderByStartedAtDesc();
    
    List<JobExecution> findByStartedAtBetweenOrderByStartedAtDesc(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT je FROM JobExecution je WHERE je.configId = :configId AND je.status = 'RUNNING'")
    List<JobExecution> findRunningJobsByConfigId(Long configId);
    
    @Query("SELECT COUNT(je) FROM JobExecution je WHERE je.configId = :configId AND je.status = 'SUCCESS'")
    Long countSuccessfulJobsByConfigId(Long configId);
    
    @Query("SELECT COUNT(je) FROM JobExecution je WHERE je.configId = :configId AND je.status = 'FAILED'")
    Long countFailedJobsByConfigId(Long configId);
}
