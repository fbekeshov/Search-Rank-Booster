package com.example.trafficbot.controller;

import com.example.trafficbot.service.BotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bot")
public class BotController {

    private final BotService botService;

    public BotController(BotService botService) {
        this.botService = botService;
    }

    @PostMapping("/start")
    public String startBot() {
        botService.start();
        return "Bot started";
    }

    @PostMapping("/stop")
    public String stopBot() {
        botService.stop();
        return "Bot stopped";
    }
}
