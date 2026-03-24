package com.example.trafficbot.service;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class TokenRefreshService {

    private static final Logger log = LoggerFactory.getLogger(TokenRefreshService.class);

    @Value("${google.analytics.credentials-path}")
    private String credentialsPath;

    private final AtomicReference<GoogleCredentials> cachedCredentials = new AtomicReference<>();
    private final AtomicReference<Long> lastRefreshTime = new AtomicReference<>(0L);
    private static final long REFRESH_INTERVAL_MS = 45 * 60 * 1000;

    public GoogleCredentials getCredentials() throws IOException {
        GoogleCredentials credentials = cachedCredentials.get();
        long currentTime = System.currentTimeMillis();
        long lastRefresh = lastRefreshTime.get();

        if (credentials == null || (currentTime - lastRefresh) > REFRESH_INTERVAL_MS) {
            log.info("Refreshing Google Analytics credentials");
            credentials = loadCredentials();
            cachedCredentials.set(credentials);
            lastRefreshTime.set(currentTime);
        }

        return credentials;
    }

    @Scheduled(fixedRate = 45 * 60 * 1000)
    public void refreshCredentialsScheduled() {
        try {
            log.info("Scheduled credential refresh triggered");
            GoogleCredentials credentials = loadCredentials();
            cachedCredentials.set(credentials);
            lastRefreshTime.set(System.currentTimeMillis());
            log.info("Credentials refreshed successfully");
        } catch (IOException e) {
            log.error("Failed to refresh credentials: {}", e.getMessage());
        }
    }

    private GoogleCredentials loadCredentials() throws IOException {
        return GoogleCredentials
                .fromStream(new FileInputStream(credentialsPath))
                .createScoped("https://www.googleapis.com/auth/analytics.readonly");
    }

    public void forceRefresh() throws IOException {
        log.info("Force refreshing Google Analytics credentials");
        GoogleCredentials credentials = loadCredentials();
        cachedCredentials.set(credentials);
        lastRefreshTime.set(System.currentTimeMillis());
        log.info("Credentials force refreshed successfully");
    }
}
