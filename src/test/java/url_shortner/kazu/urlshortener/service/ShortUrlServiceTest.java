package url_shortner.kazu.urlshortener.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import url_shortner.kazu.urlshortener.dto.CreateShortUrlRequest;
import url_shortner.kazu.urlshortener.dto.ShortUrlResponse;
import url_shortner.kazu.urlshortener.exception.DuplicateShortCodeException;
import url_shortner.kazu.urlshortener.exception.ResourceNotFoundException;
import url_shortner.kazu.urlshortener.model.ShortUrl;
import url_shortner.kazu.urlshortener.repository.ShortUrlRepository;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    @Mock
    private ShortUrlRepository shortUrlRepository;

    @InjectMocks
    private ShortUrlService shortUrlService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(shortUrlService, "baseUrl", "http://localhost:8080");
    }

    @Test
    void createShortUrlWithCustomCode() {
        CreateShortUrlRequest request = new CreateShortUrlRequest("https://example.com", "mycode");
        when(shortUrlRepository.existsByShortCode("mycode")).thenReturn(false);
        when(shortUrlRepository.save(any(ShortUrl.class))).thenAnswer(invocation -> {
            ShortUrl shortUrl = invocation.getArgument(0);
            shortUrl.setId("abc123");
            shortUrl.setCreatedAt(Instant.parse("2026-06-26T10:15:30Z"));
            return shortUrl;
        });

        ShortUrlResponse response = shortUrlService.createShortUrl(request);

        assertEquals("abc123", response.id());
        assertEquals("https://example.com", response.originalUrl());
        assertEquals("mycode", response.shortCode());
        assertEquals("http://localhost:8080/mycode", response.shortUrl());
        assertEquals(0, response.clickCount());
    }

    @Test
    void createShortUrlThrowsWhenCustomCodeAlreadyExists() {
        CreateShortUrlRequest request = new CreateShortUrlRequest("https://example.com", "taken");
        when(shortUrlRepository.existsByShortCode("taken")).thenReturn(true);

        assertThrows(DuplicateShortCodeException.class, () -> shortUrlService.createShortUrl(request));
        verify(shortUrlRepository, never()).save(any());
    }

    @Test
    void resolveOriginalUrlIncrementsClickCount() {
        ShortUrl shortUrl = ShortUrl.builder()
                .id("1")
                .shortCode("abc1234")
                .originalUrl("https://spring.io")
                .clickCount(2)
                .createdAt(Instant.now())
                .build();
        when(shortUrlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));
        when(shortUrlRepository.save(any(ShortUrl.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String originalUrl = shortUrlService.resolveOriginalUrl("abc1234");

        assertEquals("https://spring.io", originalUrl);
        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor.forClass(ShortUrl.class);
        verify(shortUrlRepository).save(captor.capture());
        assertEquals(3, captor.getValue().getClickCount());
    }

    @Test
    void getShortUrlThrowsWhenCodeMissing() {
        when(shortUrlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> shortUrlService.getShortUrl("missing"));
    }

    @Test
    void createShortUrlGeneratesCodeWhenCustomCodeNotProvided() {
        CreateShortUrlRequest request = new CreateShortUrlRequest("https://example.com/page", null);
        when(shortUrlRepository.existsByShortCode(any(String.class))).thenReturn(false);
        when(shortUrlRepository.save(any(ShortUrl.class))).thenAnswer(invocation -> {
            ShortUrl shortUrl = invocation.getArgument(0);
            shortUrl.setId("generated-id");
            return shortUrl;
        });

        ShortUrlResponse response = shortUrlService.createShortUrl(request);

        assertNotNull(response.shortCode());
        assertEquals(7, response.shortCode().length());
        assertEquals("http://localhost:8080/" + response.shortCode(), response.shortUrl());
    }
}
