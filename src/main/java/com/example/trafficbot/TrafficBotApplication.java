package com.example.trafficbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrafficBotApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrafficBotApplication.class, args);
    }
}
