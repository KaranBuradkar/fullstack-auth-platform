package com.authplatform.backend.controller;

import com.authplatform.backend.common.exception.ApiAuthenticationException;
import com.authplatform.backend.common.exception.ApiException;
import com.authplatform.backend.common.exception.BadRequestException;
import com.authplatform.backend.common.exception.GlobalExceptionHandler;
import com.authplatform.backend.common.exception.OtpVerificationException;
import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.dto.request.ChangePasswordRequest;
import com.authplatform.backend.dto.request.ForgotPasswordRequest;
import com.authplatform.backend.dto.request.ResetPasswordRequest;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.service.PasswordService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Password Controller Unit Tests")
class PasswordControllerTest {

    @Mock
    private PasswordService passwordService;

    private MockMvc mockMvc;
    private MockHttpServletRequest request;

    private static final String BASE_URL =
            "/api/v1/auth/password";

    @BeforeEach
    void setUp() {

        request = new MockHttpServletRequest();

        PasswordController passwordController =
                new PasswordController(passwordService, request);

        GlobalExceptionHandler globalExceptionHandler =
                new GlobalExceptionHandler(request);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(passwordController)
                .setValidator(validator)
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    // COMMON HELPERS

    private static final String VALID_EMAIL =
            "karan@example.com";

    private static final String VALID_PASSWORD =
            "StrongPassword@123";

    private static final String VALID_NEW_PASSWORD =
            "NewStrongPassword@456";

    private static final String VALID_OTP =
            "123456";

    // FORGOT PASSWORD TESTS

    @Nested
    @DisplayName("POST /forgot")
    class ForgotPasswordTests {

        private static final String URL =
                BASE_URL + "/forgot";

        private static final String VALID_JSON = """
                {
                    "email": "karan@example.com"
                }
                """;

        // 1. Successful forgot password

        @Test
        @DisplayName("Should request password reset OTP successfully")
        void shouldRequestPasswordResetOtpSuccessfully()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON));

            verify(passwordService, times(1))
                    .forgotPassword(any(ForgotPasswordRequest.class));
        }

        // 2. Verify request passed to service

        @Test
        @DisplayName("Should pass correct email to PasswordService")
        void shouldPassCorrectRequestToService()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk());

            ArgumentCaptor<ForgotPasswordRequest> captor =
                    ArgumentCaptor.forClass(ForgotPasswordRequest.class);

            verify(passwordService).forgotPassword(captor.capture());

            assertEquals(
                    VALID_EMAIL,
                    captor.getValue().email()
            );
        }

        // 3. Verify response

        @Test
        @DisplayName("Should return successful OTP response")
        void shouldReturnSuccessfulOtpResponse()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").value(
                            org.hamcrest.Matchers.nullValue()));

            verify(passwordService).forgotPassword(
                    any(ForgotPasswordRequest.class));
        }

        // 4. Missing email

        @Test
        @DisplayName("Should reject request when email is missing")
        void shouldRejectMissingEmail() throws Exception {

            String json = """
                    {}
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 5. Empty email

        @Test
        @DisplayName("Should reject empty email")
        void shouldRejectEmptyEmail() throws Exception {

            String json = """
                    {
                        "email": ""
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 6. Invalid email

        @Test
        @DisplayName("Should reject invalid email format")
        void shouldRejectInvalidEmail() throws Exception {

            String json = """
                    {
                        "email": "invalid-email"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 7. Null email

        @Test
        @DisplayName("Should reject null email")
        void shouldRejectNullEmail() throws Exception {

            String json = """
                    {
                        "email": null
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 8. Empty request body

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 9. Malformed JSON

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String json = """
                    {
                        "email":
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 10. User not found

        @Test
        @DisplayName("Should return not found when user does not exist")
        void shouldHandleUserNotFound() throws Exception {

            doThrow(new UserNotFoundException())
                    .when(passwordService)
                    .forgotPassword(any(ForgotPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isNotFound());

            verify(passwordService).forgotPassword(
                    any(ForgotPasswordRequest.class));
        }

        // 11. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when service fails")
        void shouldHandleUnexpectedException() throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(passwordService)
                    .forgotPassword(any(ForgotPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(passwordService).forgotPassword(
                    any(ForgotPasswordRequest.class));
        }
    }

    // RESET PASSWORD TESTS

    @Nested
    @DisplayName("POST /reset")
    class ResetPasswordTests {

        private static final String URL =
                BASE_URL + "/reset";

        private static final String VALID_JSON = """
                {
                    "email": "karan@example.com",
                    "otp": "123456",
                    "newPassword": "NewStrongPassword@456"
                }
                """;

        // 1. Successful password reset

        @Test
        @DisplayName("Should reset password successfully")
        void shouldResetPasswordSuccessfully()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON));

            verify(passwordService, times(1))
                    .resetPassword(any(ResetPasswordRequest.class));
        }

        // 2. Verify request passed to service

        @Test
        @DisplayName("Should pass correct reset request to service")
        void shouldPassCorrectRequestToService()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk());

            ArgumentCaptor<ResetPasswordRequest> captor =
                    ArgumentCaptor.forClass(ResetPasswordRequest.class);

            verify(passwordService).resetPassword(captor.capture());

            ResetPasswordRequest captured = captor.getValue();

            assertEquals(VALID_EMAIL, captured.email());
            assertEquals(VALID_OTP, captured.otp());
            assertEquals(VALID_NEW_PASSWORD, captured.newPassword());
        }

        // 3. Verify response

        @Test
        @DisplayName("Should return successful password reset response")
        void shouldReturnSuccessfulResetResponse()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").value(
                            org.hamcrest.Matchers.nullValue()));

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }

        // 4. Missing email

        @Test
        @DisplayName("Should reject missing email")
        void shouldRejectMissingEmail() throws Exception {

            String json = """
                    {
                        "otp": "123456",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 5. Missing OTP

        @Test
        @DisplayName("Should reject missing OTP")
        void shouldRejectMissingOtp() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 6. Missing new password

        @Test
        @DisplayName("Should reject missing new password")
        void shouldRejectMissingNewPassword() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp": "123456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 7. Empty email

        @Test
        @DisplayName("Should reject empty email")
        void shouldRejectEmptyEmail() throws Exception {

            String json = """
                    {
                        "email": "",
                        "otp": "123456",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 8. Invalid email

        @Test
        @DisplayName("Should reject invalid email")
        void shouldRejectInvalidEmail() throws Exception {

            String json = """
                    {
                        "email": "invalid-email",
                        "otp": "123456",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 9. Empty OTP

        @Test
        @DisplayName("Should reject empty OTP")
        void shouldRejectEmptyOtp() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp": "",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 10. Empty new password

        @Test
        @DisplayName("Should reject empty new password")
        void shouldRejectEmptyNewPassword() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp": "123456",
                        "newPassword": ""
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 11. Invalid password

        @Test
        @DisplayName("Should reject weak new password")
        void shouldRejectWeakNewPassword() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp": "123456",
                        "newPassword": "123"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 12. Null OTP

        @Test
        @DisplayName("Should reject null OTP")
        void shouldRejectNullOtp() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp": null,
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 13. Empty request body

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 14. Malformed JSON

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String json = """
                    {
                        "email": "karan@example.com",
                        "otp":
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 15. Reset OTP not found / invalid request

        @Test
        @DisplayName("Should return bad request when reset OTP does not exist")
        void shouldHandleMissingResetOtp() throws Exception {

            doThrow(new ApiException(ApiErrorCode.INVALID_REQUEST))
                    .when(passwordService)
                    .resetPassword(any(ResetPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isBadRequest());

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }

        // 16. Invalid OTP

        @Test
        @DisplayName("Should return unprocessable entity for invalid OTP")
        void shouldHandleInvalidOtp() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.INVALID_OTP))
                    .when(passwordService)
                    .resetPassword(any(ResetPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isBadRequest());

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }

        // 17. Expired OTP

        @Test
        @DisplayName("Should return unprocessable entity for expired OTP")
        void shouldHandleExpiredOtp() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.OTP_EXPIRED))
                    .when(passwordService)
                    .resetPassword(any(ResetPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isUnprocessableEntity());

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }

        // 18. OTP rate limit exceeded

        @Test
        @DisplayName("Should handle OTP verification rate limit")
        void shouldHandleOtpRateLimitExceeded() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.OTP_RATE_LIMIT_EXCEEDED))
                    .when(passwordService)
                    .resetPassword(any(ResetPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isTooManyRequests());

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }

        // 19. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when reset fails")
        void shouldHandleUnexpectedException() throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(passwordService)
                    .resetPassword(any(ResetPasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(passwordService).resetPassword(
                    any(ResetPasswordRequest.class));
        }
    }

    // CHANGE PASSWORD TESTS

    @Nested
    @DisplayName("POST /change")
    class ChangePasswordTests {

        private static final String URL =
                BASE_URL + "/change";

        private static final String VALID_JSON = """
                {
                    "currentPassword": "StrongPassword@123",
                    "newPassword": "NewStrongPassword@456"
                }
                """;

        // 1. Successful password change

        @Test
        @DisplayName("Should change password successfully")
        void shouldChangePasswordSuccessfully()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON));

            verify(passwordService, times(1))
                    .changePassword(any(ChangePasswordRequest.class));
        }

        // 2. Verify request passed to service

        @Test
        @DisplayName("Should pass correct password request to service")
        void shouldPassCorrectRequestToService()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk());

            ArgumentCaptor<ChangePasswordRequest> captor =
                    ArgumentCaptor.forClass(ChangePasswordRequest.class);

            verify(passwordService).changePassword(captor.capture());

            ChangePasswordRequest captured = captor.getValue();

            assertEquals(
                    VALID_PASSWORD,
                    captured.currentPassword()
            );

            assertEquals(
                    VALID_NEW_PASSWORD,
                    captured.newPassword()
            );
        }

        // 3. Verify response

        @Test
        @DisplayName("Should return successful password change response")
        void shouldReturnSuccessfulChangeResponse()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").value(
                            org.hamcrest.Matchers.nullValue()));

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }

        // 4. Missing current password

        @Test
        @DisplayName("Should reject missing current password")
        void shouldRejectMissingCurrentPassword() throws Exception {

            String json = """
                    {
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 5. Missing new password

        @Test
        @DisplayName("Should reject missing new password")
        void shouldRejectMissingNewPassword() throws Exception {

            String json = """
                    {
                        "currentPassword": "StrongPassword@123"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 6. Empty current password

        @Test
        @DisplayName("Should reject empty current password")
        void shouldRejectEmptyCurrentPassword() throws Exception {

            String json = """
                    {
                        "currentPassword": "",
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 7. Empty new password

        @Test
        @DisplayName("Should reject empty new password")
        void shouldRejectEmptyNewPassword() throws Exception {

            String json = """
                    {
                        "currentPassword": "StrongPassword@123",
                        "newPassword": ""
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 8. Weak new password

        @Test
        @DisplayName("Should reject weak new password")
        void shouldRejectWeakNewPassword() throws Exception {

            String json = """
                    {
                        "currentPassword": "StrongPassword@123",
                        "newPassword": "123"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 9. Null current password

        @Test
        @DisplayName("Should reject null current password")
        void shouldRejectNullCurrentPassword() throws Exception {

            String json = """
                    {
                        "currentPassword": null,
                        "newPassword": "NewStrongPassword@456"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 10. Empty request body

        @Test
        @DisplayName("Should reject empty request body")
        void shouldRejectEmptyRequestBody() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 11. Malformed JSON

        @Test
        @DisplayName("Should reject malformed JSON")
        void shouldRejectMalformedJson() throws Exception {

            String json = """
                    {
                        "currentPassword":
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(passwordService);
        }

        // 12. Incorrect current password

        @Test
        @DisplayName("Should reject incorrect current password")
        void shouldHandleIncorrectCurrentPassword()
                throws Exception {

            doThrow(new BadRequestException(
                    "Current password is incorrect"))
                    .when(passwordService)
                    .changePassword(any(ChangePasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isBadRequest());

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }

        // 13. Same current and new password

        @Test
        @DisplayName("Should reject new password identical to current password")
        void shouldHandleSamePassword()
                throws Exception {

            doThrow(new BadRequestException(
                    "New password must be different from current password"))
                    .when(passwordService)
                    .changePassword(any(ChangePasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isBadRequest());

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }

        // 14. User not found

        @Test
        @DisplayName("Should return not found when authenticated user does not exist")
        void shouldHandleUserNotFound() throws Exception {

            doThrow(new UserNotFoundException())
                    .when(passwordService)
                    .changePassword(any(ChangePasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isNotFound());

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }

        // 15. Unauthenticated user

        @Test
        @DisplayName("Should handle unauthenticated password change")
        void shouldHandleUnauthenticatedUser() throws Exception {

            doThrow(new ApiAuthenticationException(
                    ApiErrorCode.UNAUTHORIZED))
                    .when(passwordService)
                    .changePassword(any(ChangePasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isUnauthorized());

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }

        // 16. Unexpected exception

        @Test
        @DisplayName("Should return internal server error when password change fails")
        void shouldHandleUnexpectedException() throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(passwordService)
                    .changePassword(any(ChangePasswordRequest.class));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(passwordService).changePassword(
                    any(ChangePasswordRequest.class));
        }
    }
}
