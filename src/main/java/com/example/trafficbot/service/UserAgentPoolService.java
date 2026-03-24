package com.example.trafficbot.service;

import com.example.trafficbot.entity.UserAgent;
import com.example.trafficbot.repository.UserAgentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class UserAgentPoolService {

    private final UserAgentRepository userAgentRepository;
    private final Random random = new Random();

    public UserAgentPoolService(UserAgentRepository userAgentRepository) {
        this.userAgentRepository = userAgentRepository;
    }

    public String getRandomUserAgent() {
        UserAgent userAgent = userAgentRepository.findRandomActive();
        if (userAgent != null) {
            return userAgent.getUserAgent();
        }
        List<UserAgent> allActive = userAgentRepository.findByActiveTrue();
        if (!allActive.isEmpty()) {
            return allActive.get(random.nextInt(allActive.size())).getUserAgent();
        }
        throw new RuntimeException("No active user agents found in database");
    }

    public List<String> getAllUserAgents() {
        return userAgentRepository.findByActiveTrue().stream()
                .map(UserAgent::getUserAgent)
                .toList();
    }
}
