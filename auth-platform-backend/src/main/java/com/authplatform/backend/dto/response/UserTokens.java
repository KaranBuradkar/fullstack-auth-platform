package com.authplatform.backend.dto.response;

import java.time.Instant;

public record UserTokens(
        String accessToken,
        String refreshToken,
        Instant expiryDate
) {
}
