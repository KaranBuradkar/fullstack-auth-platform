package com.authplatform.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OAuth2CodeExchangeRequest(
        @NotBlank(message = "Auth code is required")
        @NotNull(message = "Auth code is required")
        String authCode
) {
}
