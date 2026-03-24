package com.example.trafficbot.repository;

import com.example.trafficbot.entity.UserAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAgentRepository extends JpaRepository<UserAgent, Long> {
    
    List<UserAgent> findByActiveTrue();
    
    @Query(value = "SELECT * FROM user_agents WHERE active = true ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    UserAgent findRandomActive();
}
