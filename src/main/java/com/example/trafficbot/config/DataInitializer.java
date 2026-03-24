package com.example.trafficbot.config;

import com.example.trafficbot.entity.BotConfig;
import com.example.trafficbot.entity.IpAddress;
import com.example.trafficbot.entity.UserAgent;
import com.example.trafficbot.repository.BotConfigRepository;
import com.example.trafficbot.repository.IpAddressRepository;
import com.example.trafficbot.repository.UserAgentRepository;
import com.example.trafficbot.service.IpAddressPoolService;
import com.example.trafficbot.service.UserAgentPoolService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final BotConfigRepository botConfigRepository;
    private final UserAgentRepository userAgentRepository;
    private final IpAddressRepository ipAddressRepository;
    private final UserAgentPoolService userAgentPoolService;
    private final IpAddressPoolService ipAddressPoolService;

    public DataInitializer(BotConfigRepository botConfigRepository,
                          UserAgentRepository userAgentRepository,
                          IpAddressRepository ipAddressRepository,
                          UserAgentPoolService userAgentPoolService,
                          IpAddressPoolService ipAddressPoolService) {
        this.botConfigRepository = botConfigRepository;
        this.userAgentRepository = userAgentRepository;
        this.ipAddressRepository = ipAddressRepository;
        this.userAgentPoolService = userAgentPoolService;
        this.ipAddressPoolService = ipAddressPoolService;
    }

    @PostConstruct
    public void init() {
        initializeUserAgents();
        initializeIpAddresses();
        initializeBotConfig();
    }

    private void initializeUserAgents() {
        if (userAgentRepository.count() == 0) {
            log.info("No user agents found. Initializing user agent pool...");
            
            String[][] userAgents = {
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36", "Chrome 120 Windows"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36", "Chrome 119 Windows"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36", "Chrome 120 Mac"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0", "Firefox 121 Windows"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:120.0) Gecko/20100101 Firefox/120.0", "Firefox 120 Windows"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Safari/605.1.15", "Safari 17.2 Mac"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Safari/605.1.15", "Safari 17.1 Mac"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0", "Edge 120 Windows"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36 Edg/119.0.0.0", "Edge 119 Windows"},
                {"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36", "Chrome 120 Linux"},
                {"Mozilla/5.0 (X11; Linux x86_64; rv:121.0) Gecko/20100101 Firefox/121.0", "Firefox 121 Linux"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36", "Chrome 119 Mac"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Safari/537.36", "Chrome 118 Windows"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 14_1) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.1 Safari/605.1.15", "Safari 17.1 Mac"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:119.0) Gecko/20100101 Firefox/119.0", "Firefox 119 Windows"},
                {"Mozilla/5.0 (X11; Ubuntu; Linux x86_64; rv:121.0) Gecko/20100101 Firefox/121.0", "Firefox 121 Ubuntu"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:121.0) Gecko/20100101 Firefox/121.0", "Firefox 121 Mac"},
                {"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 OPR/106.0.0.0", "Opera 106 Windows"},
                {"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36", "Chrome 119 Linux"},
                {"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Safari/537.36", "Chrome 118 Mac"}
            };
            
            for (String[] ua : userAgents) {
                UserAgent userAgent = new UserAgent();
                userAgent.setUserAgent(ua[0]);
                userAgent.setBrowserName(ua[1]);
                userAgent.setActive(true);
                userAgentRepository.save(userAgent);
            }
            
            log.info("Initialized {} user agents", userAgents.length);
        } else {
            log.info("User agents already exist. Skipping initialization.");
        }
    }

    private void initializeIpAddresses() {
        if (ipAddressRepository.count() == 0) {
            log.info("No IP addresses found. Initializing IP address pool...");
            
            String[][] ipAddresses = {
                {"185.220.101.1", "Europe"},
                {"185.220.101.2", "Europe"},
                {"185.220.101.3", "Europe"},
                {"185.220.101.4", "Europe"},
                {"185.220.101.5", "Europe"},
                {"185.220.101.6", "Europe"},
                {"185.220.101.7", "Europe"},
                {"185.220.101.8", "Europe"},
                {"185.220.101.9", "Europe"},
                {"185.220.101.10", "Europe"},
                {"185.220.102.1", "Europe"},
                {"185.220.102.2", "Europe"},
                {"185.220.102.3", "Europe"},
                {"185.220.102.4", "Europe"},
                {"185.220.102.5", "Europe"},
                {"185.220.103.1", "Europe"},
                {"185.220.103.2", "Europe"},
                {"185.220.103.3", "Europe"},
                {"185.220.103.4", "Europe"},
                {"185.220.103.5", "Europe"}
            };
            
            for (String[] ip : ipAddresses) {
                IpAddress ipAddress = new IpAddress();
                ipAddress.setIpAddress(ip[0]);
                ipAddress.setLocation(ip[1]);
                ipAddress.setActive(true);
                ipAddressRepository.save(ipAddress);
            }
            
            log.info("Initialized {} IP addresses", ipAddresses.length);
        } else {
            log.info("IP addresses already exist. Skipping initialization.");
        }
    }

    private void initializeBotConfig() {
        if (botConfigRepository.count() == 0) {
            log.info("No bot configurations found. Creating default configuration...");
            
            BotConfig defaultConfig = new BotConfig();
            defaultConfig.setConfigName("default");
            defaultConfig.setTargetUrl("https://www.top-everything.com");
            defaultConfig.setTargetDomain("top-everything.com");
            defaultConfig.setAgentName("Default-Agent");
            defaultConfig.setThreads(1);
            defaultConfig.setDelayMin(30);
            defaultConfig.setDelayMax(60);
            defaultConfig.setUseGoogleSearch(true);
            defaultConfig.setSearchPercentage(30);
            defaultConfig.setHeadless(true);
            defaultConfig.setSearchQuery("top baas services in Turkey");
            defaultConfig.setScrollTimes(3);
            defaultConfig.setClickLinks(2);
            defaultConfig.setUserAgent(userAgentPoolService.getRandomUserAgent());
            defaultConfig.setIpAddress(ipAddressPoolService.getRandomIpAddress());
            defaultConfig.setActive(true);
            defaultConfig.setIsCompleted(false);
            
            botConfigRepository.save(defaultConfig);
            log.info("Default bot configuration created successfully with UserAgent and IP assigned");
        } else {
            log.info("Bot configurations already exist. Skipping initialization.");
        }
    }
}
