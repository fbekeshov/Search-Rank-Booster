package com.example.trafficbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class BotService {

    private static final Logger log = LoggerFactory.getLogger(BotService.class);
    private final SeleniumVisitService seleniumVisitService;
    private final BotConfigService botConfigService;
    private ExecutorService executorService;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public BotService(SeleniumVisitService seleniumVisitService, BotConfigService botConfigService) {
        this.seleniumVisitService = seleniumVisitService;
        this.botConfigService = botConfigService;
    }

    public void start() {
        if (running.compareAndSet(false, true)) {
            int threads = botConfigService.getThreads();
            executorService = Executors.newFixedThreadPool(threads);
            log.info("Starting bot with {} threads", threads);
            for (int i = 0; i < threads; i++) {
                executorService.submit(this::runLoop);
            }
        }
    }

    public void stop() {
        running.set(false);
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    private void runLoop() {
        while (running.get()) {
            try {
                seleniumVisitService.visitOnce();
            } catch (Exception e) {
                log.error("Error during visit: {}", e.getMessage());
            }
        }
    }
}
