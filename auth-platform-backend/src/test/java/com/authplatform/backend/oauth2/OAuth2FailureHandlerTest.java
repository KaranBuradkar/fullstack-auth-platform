
package com.authplatform.backend.oauth2;

import com.authplatform.backend.config.FrontendProperties;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OAuth2 Failure Handler Unit Tests")
class OAuth2FailureHandlerTest {

    @Mock
    private FrontendProperties frontendProperties;

    private OAuth2FailureHandler failureHandler;

    private MockHttpServletRequest request;

    private MockHttpServletResponse response;

    private static final String FRONTEND_URL =
            "http://localhost:5173";

    private static final String EXPECTED_REDIRECT_URL =
            FRONTEND_URL + "/oauth2/failure?error=oauth_failed";

    @BeforeEach
    void setUp() {

        request = new MockHttpServletRequest();

        response = new MockHttpServletResponse();

        when(frontendProperties.url()).thenReturn(FRONTEND_URL);

        failureHandler = new OAuth2FailureHandler(
                frontendProperties,
                new tools.jackson.databind.ObjectMapper()
        );
    }

    @Nested
    @DisplayName("OAuth2 Authentication Failure")
    class AuthenticationFailure {

        // TC01: Redirect to frontend after authentication failure

        @Test
        @DisplayName("Should redirect to frontend when OAuth2 authentication fails")
        void shouldRedirectToFrontendWhenAuthenticationFails()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC02: Verify correct frontend URL

        @Test
        @DisplayName("Should redirect to the configured frontend URL")
        void shouldRedirectToConfiguredFrontendUrl()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Invalid credentials") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertTrue(response.getRedirectedUrl()
                    .startsWith(FRONTEND_URL));

            verify(frontendProperties, times(1)).url();
        }

        // TC03: Verify OAuth2 failure path

        @Test
        @DisplayName("Should append OAuth2 failure path to frontend URL")
        void shouldAppendOAuth2FailurePathToFrontendUrl()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertTrue(response.getRedirectedUrl()
                    .contains("/oauth2/failure"));
        }

        // TC04: Verify failure query parameter

        @Test
        @DisplayName("Should append oauth_failed error parameter")
        void shouldAppendOAuthFailedErrorParameter()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertTrue(response.getRedirectedUrl()
                    .contains("?error=oauth_failed"));
        }

        // TC05: Verify configured frontend URL is used

        @Test
        @DisplayName("Should use configured frontend URL instead of hardcoded URL")
        void shouldUseConfiguredFrontendUrl()
                throws IOException {

            String customFrontendUrl =
                    "https://my-frontend.example.com";

            when(frontendProperties.url())
                    .thenReturn(customFrontendUrl);

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    customFrontendUrl +
                            "/oauth2/failure?error=oauth_failed",
                    response.getRedirectedUrl()
            );
        }

        // TC06: Different authentication exception messages

        @Test
        @DisplayName("Should handle different authentication exception messages")
        void shouldHandleDifferentAuthenticationExceptionMessages()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Invalid OAuth2 credentials") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC07: Null authentication exception message

        @Test
        @DisplayName("Should handle authentication exception with null message")
        void shouldHandleAuthenticationExceptionWithNullMessage()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException(null) {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC08: Empty authentication exception message

        @Test
        @DisplayName("Should handle authentication exception with empty message")
        void shouldHandleAuthenticationExceptionWithEmptyMessage()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC09: Do not expose internal exception message

        @Test
        @DisplayName("Should not expose internal exception message in redirect URL")
        void shouldNotExposeExceptionMessageInRedirectUrl()
                throws IOException {

            String sensitiveMessage =
                    "Invalid client secret and authentication credentials";

            AuthenticationException exception =
                    new AuthenticationException(sensitiveMessage) {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertFalse(
                    response.getRedirectedUrl()
                            .contains(sensitiveMessage)
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC10: Do not expose sensitive authentication information

        @Test
        @DisplayName("Should not expose sensitive authentication information in redirect URL")
        void shouldNotExposeSensitiveInformationInRedirectUrl()
                throws IOException {

            String sensitiveMessage =
                    "access_token=secret-access-token"
                            + "&refresh_token=secret-refresh-token";

            AuthenticationException exception =
                    new AuthenticationException(sensitiveMessage) {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            String redirectUrl = response.getRedirectedUrl();

            assertNotNull(redirectUrl);

            assertFalse(redirectUrl.contains("secret-access-token"));

            assertFalse(redirectUrl.contains("secret-refresh-token"));

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    redirectUrl
            );
        }

        // TC11: Verify HTTP redirect status

        @Test
        @DisplayName("Should return HTTP 302 after authentication failure")
        void shouldReturnFoundStatusAfterAuthenticationFailure()
                throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    HttpServletResponse.SC_FOUND,
                    response.getStatus()
            );
        }

        // TC12: Verify Location header

        @Test
        @DisplayName("Should set correct Location header after authentication failure")
        void shouldSetCorrectLocationHeader() throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getHeader("Location")
            );
        }

        // TC13: Verify empty response body

        @Test
        @DisplayName("Should not return JSON response body after authentication failure")
        void shouldNotReturnJsonResponseBody() throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertTrue(response.getContentAsString().isEmpty());
        }

        // TC14: Verify access token is not exposed

        @Test
        @DisplayName("Should not include access token in redirect URL")
        void shouldNotExposeAccessTokenInRedirectUrl() throws IOException {

            AuthenticationException exception =
                    new AuthenticationException(
                            "access_token=secret-access-token"
                    ) {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertFalse(
                    response.getRedirectedUrl()
                            .contains("secret-access-token")
            );
        }

        // TC15: Verify refresh token is not exposed

        @Test
        @DisplayName("Should not include refresh token in redirect URL")
        void shouldNotExposeRefreshTokenInRedirectUrl() throws IOException {

            AuthenticationException exception =
                    new AuthenticationException(
                            "refresh_token=secret-refresh-token"
                    ) {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertFalse(
                    response.getRedirectedUrl()
                            .contains("secret-refresh-token")
            );
        }

        // TC16: Verify response content type

        @Test
        @DisplayName("Should not set JSON content type after redirect")
        void shouldNotSetJsonContentType() throws IOException {

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertNotEquals(
                    "application/json",
                    response.getContentType()
            );
        }

        // TC17: Verify request parameters are not used

        @Test
        @DisplayName("Should not use request parameters to construct redirect URL")
        void shouldNotUseRequestParametersInRedirectUrl()
                throws IOException {

            request.addParameter(
                    "redirect_uri",
                    "https://malicious.example.com"
            );

            request.addParameter(
                    "error",
                    "custom_error"
            );

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC18: Frontend URL with trailing slash

        @Test
        @DisplayName("Should handle frontend URL with trailing slash")
        void shouldHandleFrontendUrlWithTrailingSlash()
                throws IOException {

            when(frontendProperties.url())
                    .thenReturn(FRONTEND_URL);

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    FRONTEND_URL+"/oauth2/failure?error=oauth_failed",
                    response.getRedirectedUrl()
            );
        }

        // TC19: Frontend URL without a trailing slash

        @Test
        @DisplayName("Should handle frontend URL without trailing slash")
        void shouldHandleFrontendUrlWithoutTrailingSlash()
                throws IOException {

            when(frontendProperties.url())
                    .thenReturn(FRONTEND_URL);

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            failureHandler.onAuthenticationFailure(
                    request, response, exception
            );

            assertEquals(
                    EXPECTED_REDIRECT_URL,
                    response.getRedirectedUrl()
            );
        }

        // TC20: IOException when redirect fails

        @Test
        @DisplayName("Should propagate IOException when redirect fails")
        void shouldPropagateIOExceptionWhenRedirectFails()
                throws IOException {

            HttpServletResponse mockResponse =
                    mock(HttpServletResponse.class);

            AuthenticationException exception =
                    new AuthenticationException("Authentication failed") {};

            doThrow(new IOException("Redirect failed"))
                    .when(mockResponse)
                    .sendRedirect(EXPECTED_REDIRECT_URL);

            IOException thrownException = assertThrows(
                    IOException.class,
                    () -> failureHandler.onAuthenticationFailure(
                            request,
                            mockResponse,
                            exception
                    )
            );

            assertEquals("Redirect failed", thrownException.getMessage());

            verify(mockResponse, times(1))
                    .sendRedirect(EXPECTED_REDIRECT_URL);
        }
    }
}
