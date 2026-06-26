package url_shortner.kazu.urlshortener.service;

import java.security.SecureRandom;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import url_shortner.kazu.urlshortener.dto.CreateShortUrlRequest;
import url_shortner.kazu.urlshortener.dto.ShortUrlResponse;
import url_shortner.kazu.urlshortener.exception.DuplicateShortCodeException;
import url_shortner.kazu.urlshortener.exception.ResourceNotFoundException;
import url_shortner.kazu.urlshortener.model.ShortUrl;
import url_shortner.kazu.urlshortener.repository.ShortUrlRepository;

@Service
@RequiredArgsConstructor
public class ShortUrlService {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int GENERATED_CODE_LENGTH = 7;
    private static final int MAX_GENERATION_ATTEMPTS = 10;

    private final ShortUrlRepository shortUrlRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request) {
        String shortCode = StringUtils.hasText(request.customCode())
                ? request.customCode().trim()
                : generateUniqueCode();

        if (shortUrlRepository.existsByShortCode(shortCode)) {
            throw new DuplicateShortCodeException("Short code already exists: " + shortCode);
        }

        ShortUrl shortUrl = ShortUrl.builder()
                .originalUrl(request.url().trim())
                .shortCode(shortCode)
                .build();

        ShortUrl saved = shortUrlRepository.save(shortUrl);
        return toResponse(saved);
    }

    public ShortUrlResponse getShortUrl(String shortCode) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found for code: " + shortCode));

        return toResponse(shortUrl);
    }

    public String resolveOriginalUrl(String shortCode) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found for code: " + shortCode));

        shortUrl.setClickCount(shortUrl.getClickCount() + 1);
        shortUrlRepository.save(shortUrl);
        return shortUrl.getOriginalUrl();
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = randomCode();
            if (!shortUrlRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException("Unable to generate unique short code");
    }

    private String randomCode() {
        StringBuilder builder = new StringBuilder(GENERATED_CODE_LENGTH);
        for (int i = 0; i < GENERATED_CODE_LENGTH; i++) {
            builder.append(CHARACTERS.charAt(secureRandom.nextInt(CHARACTERS.length())));
        }
        return builder.toString();
    }

    private ShortUrlResponse toResponse(ShortUrl shortUrl) {
        String normalizedBaseUrl = Objects.requireNonNullElse(baseUrl, "http://localhost:8080").replaceAll("/$", "");
        return new ShortUrlResponse(
                shortUrl.getId(),
                shortUrl.getOriginalUrl(),
                shortUrl.getShortCode(),
                normalizedBaseUrl + "/" + shortUrl.getShortCode(),
                shortUrl.getClickCount(),
                shortUrl.getCreatedAt());
    }

    //TODO : Include Expiry time logic
    //TODO : Add seed ADMIN for deletion ops.
}
