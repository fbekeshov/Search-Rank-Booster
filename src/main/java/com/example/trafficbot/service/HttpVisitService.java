package com.example.trafficbot.service;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

@Service
public class HttpVisitService {

    private static final Logger log = LoggerFactory.getLogger(HttpVisitService.class);
    private static final Random random = new Random();

    private final ProxyRotationService proxyRotationService;
    private final UserAgentRotationService userAgentRotationService;

    @Value("${bot.target-url}")
    private String targetUrl;

    @Value("${bot.delay.min}")
    private int delayMin;

    @Value("${bot.delay.max}")
    private int delayMax;

    public HttpVisitService(
            ProxyRotationService proxyRotationService,
            UserAgentRotationService userAgentRotationService
    ) {
        this.proxyRotationService = proxyRotationService;
        this.userAgentRotationService = userAgentRotationService;
    }

    public void visitOnce() throws Exception {
        HttpHost proxy = proxyRotationService.getRandomProxy();
        Map<String, String> headers = userAgentRotationService.getRandomHeaders();

        try (CloseableHttpClient client = HttpClients.custom()
                .setProxy(proxy)
                .build()) {

            HttpGet request = new HttpGet(targetUrl);
            headers.forEach(request::addHeader);

            var response = client.execute(request);
            int status = response.getCode();
            EntityUtils.consumeQuietly(response.getEntity());

            log.info("VISIT | proxy={} | ua={} | status={}",
                    proxy,
                    headers.get("User-Agent"),
                    status
            );
        }

        int delay = delayMin + random.nextInt(delayMax - delayMin + 1);
        Thread.sleep(delay * 1000L);
    }
}
