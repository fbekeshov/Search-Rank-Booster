package com.example.trafficbot.service;

import jakarta.annotation.PostConstruct;
import org.apache.hc.core5.http.HttpHost;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class ProxyRotationService {

    private final Random random = new Random();
    private List<HttpHost> proxies;

    @PostConstruct
    void load() throws Exception {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        getClass().getClassLoader().getResourceAsStream("proxies.txt")
                )
        )) {
            proxies = br.lines()
                    .map(line -> {
                        String[] parts = line.split(":");
                        return new HttpHost(parts[0], Integer.parseInt(parts[1]));
                    })
                    .collect(Collectors.toList());
        }
    }

    public HttpHost getRandomProxy() {
        return proxies.get(random.nextInt(proxies.size()));
    }
}
