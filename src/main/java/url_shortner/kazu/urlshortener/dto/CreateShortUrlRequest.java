package url_shortner.kazu.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateShortUrlRequest(
        @NotBlank(message = "URL is required")
        @Pattern(
                regexp = "^(https?://).+",
                message = "URL must start with http:// or https://")
        String url,

        @Pattern(
                regexp = "^[a-zA-Z0-9_-]{4,20}$",
                message = "Custom code must be 4-20 characters and contain only letters, numbers, hyphens, or underscores")
        String customCode) {
}
