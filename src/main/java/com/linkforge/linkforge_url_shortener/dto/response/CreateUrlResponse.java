package com.linkforge.linkforge_url_shortener.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateUrlResponse(
UUID id,
String originalUrl,
String shortCode,
String shortUrl,
OffsetDateTime createdAt,
OffsetDateTime expiresAt
) {
}
