package url_shortner.kazu.urlshortener.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import url_shortner.kazu.urlshortener.dto.CreateShortUrlRequest;
import url_shortner.kazu.urlshortener.dto.ShortUrlResponse;
import url_shortner.kazu.urlshortener.service.ShortUrlService;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
@Tag(name = "URL Shortener", description = "APIs for creating and managing short URLs")
public class ShortUrlController {

    private final ShortUrlService shortUrlService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a short URL")
    public ShortUrlResponse createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
        return shortUrlService.createShortUrl(request);
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Get short URL details")
    public ShortUrlResponse getShortUrl(@PathVariable String shortCode) {
        return shortUrlService.getShortUrl(shortCode);
    }
}
