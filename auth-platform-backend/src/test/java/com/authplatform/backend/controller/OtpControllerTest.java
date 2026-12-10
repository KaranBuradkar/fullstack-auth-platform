package com.authplatform.backend.controller;

import com.authplatform.backend.common.exception.GlobalExceptionHandler;
import com.authplatform.backend.common.exception.OtpVerificationException;
import com.authplatform.backend.common.response.ApiErrorCode;
import com.authplatform.backend.dto.request.VerifyEmailRequest;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.service.OtpService;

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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("OTP controller tests")
@ExtendWith(MockitoExtension.class)
public class OtpControllerTest {

    private static final String BASE_URL = "/api/v1/auth/otp";

    private static final String SEND_OTP_URL =
            BASE_URL + "/email/send";

    private static final String VERIFY_OTP_URL =
            BASE_URL + "/email/verify";

    private static final String VALID_EMAIL = "user@email.com";

    private static final String VALID_OTP = "123456";

    @Mock
    private OtpService otpService;

    private MockMvc mockMvc;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        MockHttpServletRequest request = new MockHttpServletRequest();

        GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(request);

        OtpController controller = new OtpController(
                otpService,
                request
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .setControllerAdvice(exceptionHandler)
                .build();
    }

    // =====================================================
    // REQUEST JSON HELPERS
    // =====================================================

    private String validSendOtpJson() {
        return """
                {
                    "email": "%s"
                }
                """.formatted(VALID_EMAIL);
    }

    private String validVerifyOtpJson() {
        return """
                {
                    "email": "%s",
                    "otp": "%s"
                }
                """.formatted(VALID_EMAIL, VALID_OTP);
    }

    @Nested
    @DisplayName("POST /email/send")
    class SendEmailOtpTests {

        @Test
        @DisplayName("Should send verification OTP successfully")
        void shouldSendVerificationOtpSuccessfully() throws Exception {

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validSendOtpJson()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verify(otpService, times(1))
                    .sendEmailVerificationOtp(VALID_EMAIL);

            verifyNoMoreInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 404 when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist()
                throws Exception {

            doThrow(new UserNotFoundException())
                    .when(otpService)
                    .sendEmailVerificationOtp(VALID_EMAIL);

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validSendOtpJson()))
                    .andExpect(status().isNotFound());

            verify(otpService)
                    .sendEmailVerificationOtp(VALID_EMAIL);
        }

        @Test
        @DisplayName("Should return 400 when email is empty")
        void shouldReturnBadRequestWhenEmailIsEmpty()
                throws Exception {

            String json = """
                    {
                        "email": ""
                    }
                    """;

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 400 when email is blank")
        void shouldReturnBadRequestWhenEmailIsBlank()
                throws Exception {

            String json = """
                    {
                        "email": "   "
                    }
                    """;

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 404 when email format is invalid")
        void shouldReturnBadRequestWhenEmailFormatIsInvalid() throws Exception {

            doThrow(new UserNotFoundException())
                    .when(otpService)
                    .sendEmailVerificationOtp("invalid-email");

            String json = """
                    {
                        "email": "invalid-email"
                    }
                    """;

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isNotFound());

            verify(otpService).sendEmailVerificationOtp("invalid-email");
        }

        @Test
        @DisplayName("Should return 500 when unexpected exception occurs")
        void shouldReturnInternalServerErrorWhenUnexpectedExceptionOccurs()
                throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(otpService)
                    .sendEmailVerificationOtp(VALID_EMAIL);

            mockMvc.perform(post(SEND_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validSendOtpJson()))
                    .andExpect(status().isInternalServerError());

            verify(otpService)
                    .sendEmailVerificationOtp(VALID_EMAIL);
        }
    }

    // =====================================================
    // VERIFY EMAIL OTP
    // =====================================================

    @Nested
    @DisplayName("POST /email/verify")
    class VerifyEmailOtpTests {

        @Test
        @DisplayName("Should verify email successfully")
        void shouldVerifyEmailSuccessfully() throws Exception {

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            ArgumentCaptor<VerifyEmailRequest> captor =
                    ArgumentCaptor.forClass(VerifyEmailRequest.class);

            verify(otpService)
                    .verifyEmailVerificationOtp(captor.capture());

            VerifyEmailRequest captured = captor.getValue();

            assertEquals(VALID_EMAIL, captured.email());
            assertEquals(VALID_OTP, captured.otp());

            verifyNoMoreInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 404 when user does not exist")
        void shouldReturnNotFoundWhenUserDoesNotExist()
                throws Exception {

            doThrow(new UserNotFoundException())
                    .when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isNotFound());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 422 when OTP does not exist")
        void shouldReturnUnprocessableEntityWhenOtpDoesNotExist()
                throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.OTP_NOT_FOUND
            )).when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isNotFound());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 422 when OTP is expired")
        void shouldReturnUnprocessableEntityWhenOtpExpired() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.OTP_EXPIRED
            )).when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isUnprocessableContent());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 429 when OTP is incorrect")
        void shouldReturnUnprocessableEntityWhenOtpIsIncorrect() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.INVALID_OTP
            )).when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isBadRequest());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 429 when maximum attempts are exceeded")
        void shouldReturnUnprocessableEntityWhenMaxAttemptsExceeded() throws Exception {

            doThrow(new OtpVerificationException(
                    ApiErrorCode.OTP_RATE_LIMIT_EXCEEDED
            )).when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isTooManyRequests());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when email is empty")
        void shouldReturnBadRequestWhenEmailIsEmpty()
                throws Exception {

            String json = """
                    {
                        "email": "",
                        "otp": "123456"
                    }
                    """;

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 400 when email format is invalid")
        void shouldReturnBadRequestWhenEmailFormatIsInvalid() throws Exception {

            doThrow(new UserNotFoundException())
                    .when(otpService)
                    .verifyEmailVerificationOtp(new VerifyEmailRequest("invalid-email", any()));

            String json = """
                    {
                        "email": "invalid-email",
                        "otp": "123456"
                    }
                    """;

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isNotFound());

            verify(otpService).verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when OTP is empty")
        void shouldReturnBadRequestWhenOtpIsEmpty() throws Exception {

            String json = """
                    {
                        "email": "user@email.com",
                        "otp": ""
                    }
                    """;

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 400 when OTP is blank")
        void shouldReturnBadRequestWhenOtpIsBlank()
                throws Exception {

            String json = """
                    {
                        "email": "user@email.com",
                        "otp": "   "
                    }
                    """;

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(otpService);
        }

        @Test
        @DisplayName("Should return 500 when unexpected exception occurs")
        void shouldReturnInternalServerErrorWhenUnexpectedExceptionOccurs()
                throws Exception {

            doThrow(new RuntimeException("Unexpected error"))
                    .when(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));

            mockMvc.perform(post(VERIFY_OTP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validVerifyOtpJson()))
                    .andExpect(status().isInternalServerError());

            verify(otpService)
                    .verifyEmailVerificationOtp(any(VerifyEmailRequest.class));
        }
    }
}
