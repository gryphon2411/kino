package com.kino.trend_service.controllers;

import com.kino.trend_service.common.Utils;
import com.kino.trend_service.dto.Trend;
import com.kino.trend_service.service.TrendService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GenreTrendController {
    private final TrendService trendService;

    public GenreTrendController(TrendService trendService) {
        this.trendService = trendService;
    }

    @GetMapping("/trends/genres")
    public Map<String, Trend> getGenreTrends(@RequestParam(value = "minutes", defaultValue = Utils.MIN_WINDOW_TIME_MINUTES) long minutes) {
        return trendService.getGenreTrends(minutes);
    }
}
