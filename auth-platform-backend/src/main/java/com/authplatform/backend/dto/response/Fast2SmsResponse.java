package com.authplatform.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Fast2SmsResponse(

        @JsonProperty("return")
        Boolean success,

        @JsonProperty("status_code")
        Integer statusCode,

        @JsonProperty("request_id")
        String requestId,

        Object message
) {
}