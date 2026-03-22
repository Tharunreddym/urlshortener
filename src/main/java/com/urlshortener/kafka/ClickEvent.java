package com.urlshortener.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClickEvent {
    private String shortCode;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime clickedAt;
}
