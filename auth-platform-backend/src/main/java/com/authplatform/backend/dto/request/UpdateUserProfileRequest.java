package com.authplatform.backend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateUserProfileRequest(
        @Schema(
                description = "User full name",
                example = "Vijay Waghade",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String fullName,

        @Schema(
                description = "User profile picture url",
                example = "https://myimage.example.in/u/sjbvisbv.img"
        )
        String profilePictureUrl
) {
}
