package com.authplatform.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PhoneOtpVerifyRequest(

        @Schema(
                description = "Phone number",
                example = "9876543210",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Phone number is required")
        String phoneNumber,

        @NotBlank(message = "OTP is required")
        @Size(min = 6, max = 6, message = "OTP digit length must be 6")
        String otp
) {
}
