package com.urlshortener.service;

import com.urlshortener.kafka.ClickEvent;
import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final UrlRepository urlRepository;
    private final StringRedisTemplate redisTemplate;
    private final Base62Encoder encoder;
    private final KafkaTemplate<String, ClickEvent> kafkaTemplate;

    @Value("${app.cache-ttl-days:30}")
    private int cacheTtlDays;

    /**
     * Saves the long URL to Postgres, generates a Base62 short code,
     * and writes it into Redis (write-through cache).
     */
    public String shorten(String longUrl) {
        Url url = new Url();
        url.setLongUrl(longUrl);
        url.setShortCode("tmp");   // ← add this line
        url = urlRepository.save(url);

        String code = encoder.encode(url.getId());
        url.setShortCode(code);
        urlRepository.save(url);

        // Write-through: populate cache immediately so first redirect is also a cache hit
        redisTemplate.opsForValue().set(code, longUrl, Duration.ofDays(cacheTtlDays));
        log.info("Shortened {} -> {}", longUrl, code);
        return code;
    }

    /**
     * Hot redirect path — cache-first lookup, Kafka click event is fire-and-forget.
     * p99 latency target: <5ms (Redis hit path).
     */
    public String resolve(String code, HttpServletRequest req) {
        // 1. Try Redis first (sub-millisecond)
        String longUrl = redisTemplate.opsForValue().get(code);

        // 2. Cache miss — fall through to Postgres and re-warm cache
        if (longUrl == null) {
            log.debug("Cache miss for code: {}", code);
            longUrl = urlRepository.findByShortCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"))
                .getLongUrl();
            redisTemplate.opsForValue().set(code, longUrl, Duration.ofDays(cacheTtlDays));
        }

        // 3. Decouple click tracking — async Kafka publish, zero redirect latency impact
        String finalLongUrl = longUrl;
        kafkaTemplate.send("click-events", new ClickEvent(
            code,
            req.getRemoteAddr(),
            req.getHeader("User-Agent"),
            LocalDateTime.now()
        ));

        return finalLongUrl;
    }
}
