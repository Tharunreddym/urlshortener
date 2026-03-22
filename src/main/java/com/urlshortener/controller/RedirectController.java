package com.urlshortener.controller;

import com.urlshortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlShortenerService service;

    /**
     * The hot path — resolves a short code and issues a 301 redirect.
     * Cache-first: p99 < 5ms via Redis (ElastiCache in production).
     */
    @GetMapping("/{code:[A-Za-z0-9]{1,10}}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest req) {
        String longUrl = service.resolve(code, req);
        return ResponseEntity
            .status(HttpStatus.MOVED_PERMANENTLY)
            .header(HttpHeaders.LOCATION, longUrl)
            .build();
    }
}
