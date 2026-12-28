package com.authplatform.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record PhoneOtpResentRequest(
        @Schema(
                description = "Phone number",
                example = "9876543210",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Phone number is required")
        String phoneNumber
) {
}
