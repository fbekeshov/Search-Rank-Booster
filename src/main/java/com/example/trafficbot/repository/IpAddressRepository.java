package com.example.trafficbot.repository;

import com.example.trafficbot.entity.IpAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IpAddressRepository extends JpaRepository<IpAddress, Long> {
    
    List<IpAddress> findByActiveTrue();
    
    @Query(value = "SELECT * FROM ip_addresses WHERE active = true ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    IpAddress findRandomActive();
}
