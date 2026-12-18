package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.common.response.ApiResponse;
import com.authplatform.backend.config.FrontendProperties;
import com.authplatform.backend.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2FailureHandler.class);
    private final FrontendProperties frontendProperties;
    private final ObjectMapper objectMapper;

    public OAuth2FailureHandler(FrontendProperties frontendProperties, ObjectMapper objectMapper) {
        this.frontendProperties = frontendProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {
        log.error("Authentification Failed", exception);

        ApiErrorCode code = ApiErrorCode.OAUTH2_AUTHENTICATION_FAILED;

        // Create AuthResponse
        ApiResponse<Void> error = ApiResponse.error(
                code.status().value(),
                code.name(),
                code.message(),
                null,
                request.getRequestURI(),
                request.getRequestId()
        );

        // Return JSON response
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getWriter(), error);

        response.sendRedirect(
                frontendProperties.url() +
                        "/oauth2/failure?error=oauth_failed"
        );
    }
}