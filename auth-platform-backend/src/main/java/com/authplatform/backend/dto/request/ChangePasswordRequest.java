package com.authplatform.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "current email required")
        String currentPassword,

        @NotBlank(message = "new password required")
        @Size(min = 8, max = 128, message = "Password length must be between 6 to 128")
        String newPassword
) {
}
