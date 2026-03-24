package com.example.trafficbot.service;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class UserAgentRotationService {

    private final Random random = new Random();
    private List<String> userAgents;

    @PostConstruct
    void load() throws Exception {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(getClass().getClassLoader().getResourceAsStream("user-agents.txt")))) {
            userAgents = br.lines().toList();
        }
    }

    public Map<String, String> getRandomHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", userAgents.get(random.nextInt(userAgents.size())));
        headers.put("Accept", "*/*");
        headers.put("Accept-Language", "en-US,en;q=0.9");
        return headers;
    }
}
