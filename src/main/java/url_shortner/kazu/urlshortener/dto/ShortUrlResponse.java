package url_shortner.kazu.urlshortener.dto;

import java.time.Instant;

public record ShortUrlResponse(
        String id,
        String originalUrl,
        String shortCode,
        String shortUrl,
        long clickCount,
        Instant createdAt) {
}
