package com.urlshortener.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final JdbcTemplate jdbc;

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        long totalClicks = jdbc.queryForObject(
            "SELECT COUNT(*) FROM clicks", Long.class
        );

        List<Map<String, Object>> topUrls = jdbc.queryForList(
            "SELECT short_code, COUNT(*) AS clicks " +
            "FROM clicks GROUP BY short_code " +
            "ORDER BY clicks DESC LIMIT 10"
        );

        List<Map<String, Object>> clicksOverTime = jdbc.queryForList(
            "SELECT DATE_TRUNC('day', clicked_at) AS day, COUNT(*) AS clicks " +
            "FROM clicks GROUP BY day ORDER BY day DESC LIMIT 30"
        );

        return Map.of(
            "totalClicks",    totalClicks,
            "topUrls",        topUrls,
            "clicksOverTime", clicksOverTime
        );
    }

    @GetMapping("/url/{code}")
    public Map<String, Object> byCode(@PathVariable String code) {
        long total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM clicks WHERE short_code = ?", Long.class, code
        );

        List<Map<String, Object>> byDay = jdbc.queryForList(
            "SELECT DATE_TRUNC('day', clicked_at) AS day, COUNT(*) AS clicks " +
            "FROM clicks WHERE short_code = ? GROUP BY day ORDER BY day DESC LIMIT 30",
            code
        );

        return Map.of("shortCode", code, "totalClicks", total, "byDay", byDay);
    }
}
