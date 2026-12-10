package com.authplatform.backend.dto.request;

import com.authplatform.backend.entity.enums.AuthProvider;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @Schema(
                description = "Registered user email",
                example = "user@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @Email
        @NotBlank(message = "Email is required")
        String email,

        @Schema(
                description = "Registered user password",
                example = "Password@123",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 128, message = "Password length must be between 6 to 128")
        String password,

        @Schema(
                description = "Auth Provider",
                example = "LOCAL",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "Provider is required")
        AuthProvider provider
) {
}
