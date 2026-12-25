package com.authplatform.backend.dto.request;

import com.authplatform.backend.common.annotations.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @Email(message = "Invalid email")
        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "OTP is required")
        @Size(min = 6, max = 6, message = "OTP digit length must be 6")
        String otp,

        @NotBlank(message = "Password is required")
        @StrongPassword
        String newPassword

) {
}