package com.authplatform.backend.security;

import java.util.Set;

public final class SecurityEndpoints {

    private SecurityEndpoints() {
        // Utility class
    }

    public static final String AUTH_BASE = "/api/v1/auth";
    public static final String OAUTH2_BASE = "/api/v1/oauth2";

    // Public endpoints in Spring Security
    public static final String[] PUBLIC_URL_PATTERNS = {
            // Root
            "/",

            // Authentication
            AUTH_BASE + "/register",
            AUTH_BASE + "/login",
            AUTH_BASE + "/refresh",

            // Password management
            AUTH_BASE + "/password/forgot",
            AUTH_BASE + "/password/reset",

            // API documentation
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",

            // OAuth2
            "/oauth2",
            "/login/oauth2",
            "/error",
            OAUTH2_BASE + "/exchange",

            // Phone
            AUTH_BASE + "/phone/register/request-otp",
            AUTH_BASE + "/otp/phone/send",
            AUTH_BASE + "/otp/phone/verify"
    };

    // Endpoints that do not require JWT authentication
    public static final Set<String> JWT_SKIP_EXACT = Set.of(
            AUTH_BASE + "/login",
            AUTH_BASE + "/register",
            AUTH_BASE + "/refresh",
            AUTH_BASE + "/password/forgot",
            AUTH_BASE + "/password/reset",

            // API documentation
            "/swagger-ui",
            "/swagger-ui/index.html",
            "/v3/api-docs/**",

            // OAuth2
            "/oauth2",
            "/login/oauth2",
            "/error",
            OAUTH2_BASE + "/exchange",

            // Phone
            AUTH_BASE + "/phone/register/request-otp",
            AUTH_BASE + "/otp/phone/send",
            AUTH_BASE + "/otp/phone/verify"
    );

    // Endpoints that unverified users may access
    public static final Set<String> UNVERIFIED_USER_ALLOWED = Set.of(
            // Email
            AUTH_BASE + "/otp/email/send",
            AUTH_BASE + "/otp/email/verify",
            // Phone
            AUTH_BASE + "/otp/phone/send",
            AUTH_BASE + "/otp/phone/verify"
    );

    public static boolean shouldSkipJwt(String uri) {
        return JWT_SKIP_EXACT.contains(uri);
    }

    public static boolean startsWith(String uri) {
        return uri.startsWith("/swagger-ui") ||
                uri.startsWith("/v3/api-docs") ||
                uri.startsWith("/swagger-resources") ||
                uri.startsWith("/webjars") ||
                uri.startsWith("/v3/api-docs/swagger-config") ||
                uri.startsWith("/oauth2") ||
                uri.startsWith("/login/oauth2") ||
                uri.startsWith("/error");
    }

    public static boolean canAccessWithoutVerifiedEmail(String uri) {
        return UNVERIFIED_USER_ALLOWED.contains(uri);
    }
}
