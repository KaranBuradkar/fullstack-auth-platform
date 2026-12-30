package com.authplatform.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record PhoneRegisterRequest (

        @Schema(
                description = "User full name",
                example = "Vijay Waghade",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Full Name is required")
        String fullName,

        @Schema(
                description = "User phone number",
                example = "9876543210",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Phone number is required")
        String phoneNumber
) {
}
