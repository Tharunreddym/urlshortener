package com.urlshortener.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClickConsumer {

    private final JdbcTemplate jdbc;

    @KafkaListener(topics = "click-events", groupId = "analytics-group")
    public void consume(ClickEvent event) {
        try {
            jdbc.update(
                "INSERT INTO clicks (short_code, clicked_at, ip_address, user_agent) VALUES (?, ?, ?, ?)",
                event.getShortCode(),
                event.getClickedAt(),
                event.getIpAddress(),
                event.getUserAgent()
            );
            log.debug("Recorded click for short code: {}", event.getShortCode());
        } catch (Exception e) {
            log.error("Failed to persist click event for {}: {}", event.getShortCode(), e.getMessage());
        }
    }
}
