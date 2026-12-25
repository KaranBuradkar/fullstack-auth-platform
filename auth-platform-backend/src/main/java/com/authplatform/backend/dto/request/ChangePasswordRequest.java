package com.authplatform.backend.dto.request;

import com.authplatform.backend.common.annotations.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "current email required")
        String currentPassword,

        @NotBlank(message = "new password required")
        @StrongPassword
        String newPassword
) {
}
