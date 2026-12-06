package com.linkforge.linkforge_url_shortener.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUrlRequest(
        @NotBlank(message = "Original URL cannot be empty")
        @Size(max=2048,message="URL cannot exceed 2048 characters")
   String originalUrl
) {
}
