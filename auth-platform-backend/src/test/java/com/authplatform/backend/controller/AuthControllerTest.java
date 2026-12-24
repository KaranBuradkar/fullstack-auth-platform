package com.authplatform.backend.controller;

import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.exception.GlobalExceptionHandler;
import com.authplatform.backend.common.exception.RefreshTokenExpiredException;
import com.authplatform.backend.common.exception.RefreshTokenRevokedException;
import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.dto.request.LoginRequest;
import com.authplatform.backend.dto.request.RegisterRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.dto.response.UserTokenResponse;
import com.authplatform.backend.entity.enums.AuthProvider;
import com.authplatform.backend.entity.enums.Role;
import com.authplatform.backend.entity.enums.Status;
import com.authplatform.backend.exception.UserAlreadyExistsException;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.exception.UserTokenNotFoundException;
import com.authplatform.backend.service.AuthService;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;

@DisplayName("Auth Controller Unit Tests")
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private MockHttpServletRequest request;

    @Mock
    private MockHttpServletResponse response;

    @Mock
    private GlobalExceptionHandler globalExceptionHandler;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        request = new MockHttpServletRequest();

        authController = new AuthController(authService, request, response);

        globalExceptionHandler = new GlobalExceptionHandler(request);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .setValidator(validator)
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    @AfterEach
    void tearDown() {
        // No shared security context or persistent state
    }


    @Nested
    @DisplayName("POST /register")
    class RegisterTests {

        private static final String REGISTER_URL = "/api/v1/auth/register";

        private static final String VALID_REGISTER_JSON = """
            {
                "fullName": "karan",
                "email": "karan@example.com",
                "password": "StrongPassword@123",
                "provider": "LOCAL"
            }
            """;

        @Test
        @DisplayName("Should register user successfully")
        void shouldRegisterUserSuccessfully() throws Exception {

            when(authService.register(any())).thenReturn(null);

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REGISTER_JSON))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verify(authService, times(1))
                    .register(any());
        }

        @Test
        @DisplayName("Should pass the correct request to AuthService")
        void shouldPassCorrectRequestToAuthService() throws Exception {

            when(authService.register(any())).thenReturn(null);

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REGISTER_JSON))
                    .andExpect(status().isCreated());

            ArgumentCaptor<RegisterRequest>
                    captor = ArgumentCaptor.forClass(
                    com.authplatform.backend.dto.request.RegisterRequest.class
            );

            verify(authService).register(captor.capture());

            var capturedRequest = captor.getValue();

            assertEquals("karan", capturedRequest.fullName());
            assertEquals("karan@example.com", capturedRequest.email());
            assertEquals("StrongPassword@123", capturedRequest.password());
        }

        @Test
        @DisplayName("Should return the registration response")
        void shouldReturnRegistrationResponse() throws Exception {

            AuthResponse authResponse = new AuthResponse(
                    1L, "Test Name", "user@email.com", Role.CLIENT,
                    "profile-url", false, Status.ACTIVE, AuthProvider.LOCAL,
                    "access-token", "refresh-token",
                    Instant.now().plusSeconds(300), Instant.now(), Instant.now()
            );

            when(authService.register(any()))
                    .thenReturn(authResponse);

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REGISTER_JSON))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ))
                    // Replace these JSON paths with your ApiResponse fields
                    .andExpect(jsonPath("$.data").exists());

            verify(authService).register(any());
        }

        @Test
        @DisplayName("Should reject request with missing required fields")
        void shouldRejectRequestWithMissingRequiredFields() throws Exception {

            String json = """
                {
                    "username": "",
                    "email": "",
                    "password": ""
                }
                """;

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Should reject invalid email")
        void shouldRejectInvalidEmail() throws Exception {

            String json = """
                {
                    "username": "karan",
                    "email": "invalid-email",
                    "password": "StrongPassword@123"
                }
                """;

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Should reject invalid password")
        void shouldRejectInvalidPassword() throws Exception {

            String json = """
                {
                    "username": "karan",
                    "email": "karan@example.com",
                    "password": "123"
                }
                """;

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String malformedJson = """
                {
                    "fullName": "karan",
                    "email": "karan@example.com",
                    "password":
                }
                """;

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        @Test
        @DisplayName("Should return conflict when email already exists")
        void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

            UserAlreadyExistsException exception = new UserAlreadyExistsException();
            when(authService.register(any()))
                    .thenThrow(exception);

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REGISTER_JSON))
                    .andExpect(status().isConflict());

            verify(authService, times(1)).register(any());
        }

        @Test
        @DisplayName("Should return internal server error when service fails")
        void shouldReturnInternalServerErrorWhenServiceFails() throws Exception {

            when(authService.register(any()))
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REGISTER_JSON))
                    .andExpect(status().isInternalServerError());

            verify(authService, times(1)).register(any());
        }

        @Test
        @DisplayName("Should not call service when request validation fails")
        void shouldNotCallServiceWhenRequestValidationFails() throws Exception {

            String invalidJson = """
                {
                    "username": "",
                    "email": "invalid-email",
                    "password": "123"
                }
                """;

            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }
    }

    @Nested
    @DisplayName("POST /login")
    class LoginTests {

        private static final String LOGIN_URL = "/api/v1/auth/login";

        private static final String VALID_LOGIN_JSON = """
        {
            "email": "karan@example.com",
            "password": "StrongPassword@123",
            "provider": "LOCAL"
        }
        """;

        private AuthResponse createAuthResponse() {

            Instant now = Instant.now();

            return new AuthResponse(
                    1L,
                    "Karan",
                    "karan@example.com",
                    Role.CLIENT,
                    "profile-url",
                    false,
                    Status.ACTIVE,
                    AuthProvider.LOCAL,
                    "access-token",
                    "refresh-token",
                    now.plusSeconds(300),
                    now,
                    now
            );
        }

        // 1. Successful login

        @Test
        @DisplayName("Should login user successfully")
        void shouldLoginUserSuccessfully() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenReturn(createAuthResponse());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verify(authService, times(1))
                    .login(any(LoginRequest.class));
        }

        // 2. Verify request passed to service

        @Test
        @DisplayName("Should pass correct login request to AuthService")
        void shouldPassCorrectRequestToAuthService() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenReturn(createAuthResponse());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isOk());

            ArgumentCaptor<LoginRequest> captor =
                    ArgumentCaptor.forClass(LoginRequest.class);

            verify(authService).login(captor.capture());

            LoginRequest capturedRequest = captor.getValue();

            assertEquals("karan@example.com", capturedRequest.email());
            assertEquals("StrongPassword@123", capturedRequest.password());
        }

        // 3. Verify response

        @Test
        @DisplayName("Should return authentication response")
        void shouldReturnAuthenticationResponse() throws Exception {

            AuthResponse response = createAuthResponse();

            when(authService.login(any(LoginRequest.class)))
                    .thenReturn(response);

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ))
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.email")
                            .value("karan@example.com"))
                    .andExpect(jsonPath("$.data.accessToken")
                            .value("access-token"))
                    .andExpect(jsonPath("$.data.refreshToken")
                            .value("refresh-token"));

            verify(authService).login(any(LoginRequest.class));
        }

        // 4. Missing email

        @Test
        @DisplayName("Should reject login when email is missing")
        void shouldRejectMissingEmail() throws Exception {

            String json = """
            {
                "password": "StrongPassword@123"
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 5. Missing password

        @Test
        @DisplayName("Should reject login when password is missing")
        void shouldRejectMissingPassword() throws Exception {

            String json = """
            {
                "email": "karan@example.com"
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 6. Empty email

        @Test
        @DisplayName("Should reject empty email")
        void shouldRejectEmptyEmail() throws Exception {

            String json = """
            {
                "email": "",
                "password": "StrongPassword@123"
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 7. Invalid email

        @Test
        @DisplayName("Should reject invalid email format")
        void shouldRejectInvalidEmail() throws Exception {

            String json = """
            {
                "email": "invalid-email",
                "password": "StrongPassword@123"
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 8. Empty password

        @Test
        @DisplayName("Should reject empty password")
        void shouldRejectEmptyPassword() throws Exception {

            String json = """
            {
                "email": "karan@example.com",
                "password": ""
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 9. Empty request body

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 10. Malformed JSON

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String malformedJson = """
            {
                "email": "karan@example.com",
                "password":
            }
            """;

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 11. Invalid credentials

        @Test
        @DisplayName("Should return unauthorized for invalid credentials")
        void shouldReturnUnauthorizedForInvalidCredentials()
                throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new BadCredentialsException(
                            "Invalid credentials"
                    ));

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isUnauthorized());

            verify(authService).login(any(LoginRequest.class));
        }

        // 12. User not found

        @Test
        @DisplayName("Should return unauthorized when user is not found")
        void shouldReturnUnauthorizedWhenUserNotFound() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new UserNotFoundException());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isNotFound());

            verify(authService).login(any(LoginRequest.class));
        }

        // 13. Disabled account

        @Test
        @DisplayName("Should reject login when account is disabled")
        void shouldRejectDisabledAccount() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new DisabledException(
                            "Account is disabled"
                    ));

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isUnauthorized());

            verify(authService).login(any(LoginRequest.class));
        }

        // 14. Locked account

        @Test
        @DisplayName("Should reject login when account is locked")
        void shouldRejectLockedAccount() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new LockedException(
                            "Account is locked"
                    ));

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isUnauthorized());

            verify(authService).login(any(LoginRequest.class));
        }

        // 15. Refresh token record not found

        @Test
        @DisplayName("Should handle missing user token during login")
        void shouldHandleMissingUserToken() throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new UserTokenNotFoundException());

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isNotFound());

            verify(authService).login(any(LoginRequest.class));
        }

        // 16. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when service fails")
        void shouldReturnInternalServerErrorWhenServiceFails()
                throws Exception {

            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(post(LOGIN_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_LOGIN_JSON))
                    .andExpect(status().isInternalServerError());

            verify(authService).login(any(LoginRequest.class));
        }
    }

    @Nested
    @DisplayName("POST /refresh")
    class RefreshTokenTests {

        private static final String REFRESH_URL =
                "/api/v1/auth/refresh";

        private static final String VALID_REFRESH_TOKEN =
                "valid-refresh-token";

        private static final String VALID_REFRESH_JSON = """
        {
            "refreshToken": "valid-refresh-token"
        }
        """;

        private UserTokenResponse createTokenResponse() {

            return new UserTokenResponse(
                    "new-access-token",
                    "new-refresh-token",
                    Instant.now().plusSeconds(3600)
            );
        }

        // 1. Successful token refresh

        @Test
        @DisplayName("Should refresh tokens successfully")
        void shouldRefreshTokensSuccessfully() throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenReturn(createTokenResponse());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verify(authService, times(1))
                    .refreshToken(VALID_REFRESH_TOKEN);
        }

        // 2. Verify the correct refresh token passed to service

        @Test
        @DisplayName("Should pass correct refresh token to AuthService")
        void shouldPassCorrectRefreshTokenToAuthService()
                throws Exception {

            when(authService.refreshToken(anyString()))
                    .thenReturn(createTokenResponse());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isOk());

            ArgumentCaptor<String> captor =
                    ArgumentCaptor.forClass(String.class);

            verify(authService).refreshToken(captor.capture());

            assertEquals(
                    VALID_REFRESH_TOKEN,
                    captor.getValue()
            );
        }

        // 3. Verify response data

        @Test
        @DisplayName("Should return newly generated authentication tokens")
        void shouldReturnNewAuthenticationTokens() throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenReturn(createTokenResponse());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.accessToken")
                            .value("new-access-token"))
                    .andExpect(jsonPath("$.data.refreshToken")
                            .value("new-refresh-token"));

            verify(authService).refreshToken(VALID_REFRESH_TOKEN);
        }

        // 4. Missing refresh token

        @Test
        @DisplayName("Should reject request when refresh token is missing")
        void shouldRejectMissingRefreshToken() throws Exception {

            String json = """
            {}
            """;

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 5. Empty refresh token

        @Test
        @DisplayName("Should reject empty refresh token")
        void shouldRejectEmptyRefreshToken() throws Exception {

            String json = """
            {
                "refreshToken": ""
            }
            """;

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 6. Null refresh token

        @Test
        @DisplayName("Should reject null refresh token")
        void shouldRejectNullRefreshToken() throws Exception {

            String json = """
            {
                "refreshToken": null
            }
            """;

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 7. Empty request body

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 8. Malformed JSON

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String malformedJson = """
            {
                "refreshToken":
            }
            """;

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(malformedJson))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(authService);
        }

        // 9. Refresh token not found

        @Test
        @DisplayName("Should handle refresh token not found")
        void shouldHandleRefreshTokenNotFound() throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenThrow(new UserTokenNotFoundException());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isNotFound());

            verify(authService).refreshToken(VALID_REFRESH_TOKEN);
        }

        // 10. Expired refresh token

        @Test
        @DisplayName("Should reject expired refresh token")
        void shouldRejectExpiredRefreshToken() throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenThrow(new RefreshTokenExpiredException());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isUnauthorized());

            verify(authService).refreshToken(VALID_REFRESH_TOKEN);
        }

        // 11. Revoked refresh token

        @Test
        @DisplayName("Should reject revoked refresh token")
        void shouldRejectRevokedRefreshToken() throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenThrow(new RefreshTokenRevokedException());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isUnauthorized());

            verify(authService).refreshToken(VALID_REFRESH_TOKEN);
        }

        // 12. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when service fails")
        void shouldReturnInternalServerErrorWhenServiceFails()
                throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isInternalServerError());

            verify(authService).refreshToken(VALID_REFRESH_TOKEN);
        }

        // 13. Verify service called exactly once

        @Test
        @DisplayName("Should invoke refresh service exactly once")
        void shouldInvokeRefreshServiceExactlyOnce()
                throws Exception {

            when(authService.refreshToken(VALID_REFRESH_TOKEN))
                    .thenReturn(createTokenResponse());

            mockMvc.perform(post(REFRESH_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_REFRESH_JSON))
                    .andExpect(status().isOk());

            verify(authService, times(1))
                    .refreshToken(VALID_REFRESH_TOKEN);

            verifyNoMoreInteractions(authService);
        }
    }

    @Nested
    @DisplayName("POST /logout")
    class LogoutTests {

        private static final String LOGOUT_URL =
                "/api/v1/auth/logout";

        private static final String USER_EMAIL =
                "karan@example.com";

        private Authentication createAuthentication() {

            return new UsernamePasswordAuthenticationToken(
                    USER_EMAIL,
                    null
            );
        }

        // 1. Successful logout

        @Test
        @DisplayName("Should logout user successfully")
        void shouldLogoutUserSuccessfully() throws Exception {

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verify(authService, times(1)).logout(USER_EMAIL);
        }

        // 2. Verify authenticated user's email

        @Test
        @DisplayName("Should pass authenticated user's email to AuthService")
        void shouldPassAuthenticatedEmailToAuthService()
                throws Exception {

            Authentication authentication = createAuthentication();

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(authentication))
                    .andExpect(status().isOk());

            ArgumentCaptor<String> emailCaptor =
                    ArgumentCaptor.forClass(String.class);

            verify(authService).logout(emailCaptor.capture());

            assertEquals(USER_EMAIL, emailCaptor.getValue());
        }

        // 3. Verify logout response

        @Test
        @DisplayName("Should return successful logout response")
        void shouldReturnSuccessfulLogoutResponse()
                throws Exception {

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ))
                    .andExpect(jsonPath("$.data").value(
                            org.hamcrest.Matchers.nullValue()
                    ));

            verify(authService).logout(USER_EMAIL);
        }

        // 4. Verify service called exactly once

        @Test
        @DisplayName("Should invoke logout service exactly once")
        void shouldInvokeLogoutServiceExactlyOnce()
                throws Exception {

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isOk());

            verify(authService, times(1)).logout(USER_EMAIL);
            verifyNoMoreInteractions(authService);
        }

        // 5. User not found

        @Test
        @DisplayName("Should handle logout when user does not exist")
        void shouldHandleUserNotFound() throws Exception {

            doThrow(new ApiException(ApiErrorCode.EMAIL_NOT_FOUND))
                    .when(authService).logout(USER_EMAIL);

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isNotFound());

            verify(authService).logout(USER_EMAIL);
        }

        // 6. User token not found

        @Test
        @DisplayName("Should handle logout when user token does not exist")
        void shouldHandleUserTokenNotFound() throws Exception {

            doThrow(new UserTokenNotFoundException())
                    .when(authService).logout(USER_EMAIL);

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isNotFound());

            verify(authService).logout(USER_EMAIL);
        }

        // 7. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when logout fails")
        void shouldReturnInternalServerErrorWhenLogoutFails()
                throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(authService).logout(USER_EMAIL);

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(createAuthentication()))
                    .andExpect(status().isInternalServerError());

            verify(authService).logout(USER_EMAIL);
        }

        // 8. Different authenticated user

        @Test
        @DisplayName("Should logout the currently authenticated user")
        void shouldLogoutCurrentlyAuthenticatedUser()
                throws Exception {

            String anotherEmail = "another@example.com";

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            anotherEmail,
                            null
                    );

            mockMvc.perform(post(LOGOUT_URL)
                            .principal(authentication))
                    .andExpect(status().isOk());

            verify(authService).logout(anotherEmail);
            verify(authService, never()).logout(USER_EMAIL);
        }
    }
}
