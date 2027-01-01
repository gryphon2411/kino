package com.kino.trend_service.controllers;

import com.kino.trend_service.dto.Trend;
import com.kino.trend_service.service.TrendService;
import com.kino.trend_service.common.Utils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TitleTrendController {
    private final TrendService trendService;

    public TitleTrendController(TrendService trendService) {
        this.trendService = trendService;
    }

    @GetMapping("/trends/titles")
    public Map<String, Trend> getTitleTrends(@RequestParam(value = "minutes", defaultValue = Utils.MIN_WINDOW_TIME_MINUTES) long minutes) {
        return trendService.getTitleTrends(minutes);
    }
}
