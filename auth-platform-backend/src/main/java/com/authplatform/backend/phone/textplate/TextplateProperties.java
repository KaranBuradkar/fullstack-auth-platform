package com.authplatform.backend.phone.textplate;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sms.textplate")
public record TextplateProperties(
        @NotBlank
        String baseUrl,
        @NotBlank
        String apiToken,
        String templateId,
        String otpExpiry
) {
}