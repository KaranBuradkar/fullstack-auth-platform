
package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.exception.GlobalExceptionHandler;
import com.authplatform.backend.common.response.ApiSuccessCode;
import com.authplatform.backend.dto.request.OAuth2CodeExchangeRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.entity.enums.AuthProvider;
import com.authplatform.backend.entity.enums.Role;
import com.authplatform.backend.entity.enums.Status;
import com.authplatform.backend.exception.OAuth2ExchangeCodeInvalidException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OAuth2 Controller Unit Tests")
public class OAuth2ControllerTest {

    @Mock
    private OAuth2Service oAuth2Service;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    private OAuth2Controller oAuth2Controller;

    private MockHttpServletRequest request;

    @Nested
    @DisplayName("Exchange OAuth2 Code")
    class ExchangeCode {

        private static final String URL = "/api/v1/oauth2/exchange";

        private static final String AUTH_CODE = "valid-oauth-code";

        private static final String VALID_JSON = """
                {
                    "authCode": "valid-oauth-code"
                }
                """;
        private AuthResponse createAuthResponse() {

            Instant now = Instant.now();

            return new AuthResponse(
                    1L,
                    "Karan",
                    "user@email.com",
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

        @BeforeEach
        void setUp() {

            objectMapper = new ObjectMapper();

            request = new MockHttpServletRequest();

            oAuth2Controller = new OAuth2Controller(
                    request, oAuth2Service);

            GlobalExceptionHandler globalExceptionHandler =
                    new GlobalExceptionHandler(request);

            LocalValidatorFactoryBean validator =
                    new LocalValidatorFactoryBean();

            validator.afterPropertiesSet();

            mockMvc = MockMvcBuilders
                    .standaloneSetup(oAuth2Controller)
                    .setValidator(validator)
                    .setControllerAdvice(globalExceptionHandler)
                    .build();
        }

        private AuthResponse mockAuthResponse() {
            return mock(AuthResponse.class);
        }

        private String createRequest(String authCode) throws Exception {
            return objectMapper.writeValueAsString(
                    new OAuth2CodeExchangeRequest(authCode)
            );
        }

        // TC01: Successful OAuth2 code exchange

        @Test
        @DisplayName("Should return 200 when OAuth2 code exchange is successful")
        void shouldReturnOkWhenCodeExchangeIsSuccessful() throws Exception {

            AuthResponse response = createAuthResponse();

            when(oAuth2Service.exchangeCode(
                    new OAuth2CodeExchangeRequest(AUTH_CODE)))
                    .thenReturn(response);

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC02: Verify JSON response content type

        @Test
        @DisplayName("Should return application/json content type")
        void shouldReturnJsonContentType() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));
        }

        // TC03: Verify response body is not empty

        @Test
        @DisplayName("Should return a non-empty response body")
        void shouldReturnNonEmptyResponseBody() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            MvcResult result = mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk())
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();

            assertNotNull(responseBody);
            assertFalse(responseBody.isBlank());
        }

        // TC04: Verify service invocation

        @Test
        @DisplayName("Should invoke OAuth2Service exactly once")
        void shouldInvokeServiceExactlyOnce() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC05: Verify correct auth code is forwarded

        @Test
        @DisplayName("Should pass the correct auth code to service")
        void shouldPassCorrectAuthCodeToService() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk());

            verify(oAuth2Service).exchangeCode(
                    argThat((OAuth2CodeExchangeRequest request) ->
                            request != null
                                    && AUTH_CODE.equals(request.authCode())
                    )
            );
        }

        // TC06: Verify request DTO deserialization

        @Test
        @DisplayName("Should deserialize JSON into OAuth2CodeExchangeRequest")
        void shouldDeserializeRequestCorrectly() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            String requestBody = """
                    {
                        "authCode": "valid-oauth-code"
                    }
                    """;

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk());

            verify(oAuth2Service).exchangeCode(
                    argThat((OAuth2CodeExchangeRequest request) ->
                            request != null
                                    && AUTH_CODE.equals(request.authCode())
                    )
            );
        }

        // TC07: Verify service is not invoked more than once

        @Test
        @DisplayName("Should not invoke service multiple times for one request")
        void shouldNotInvokeServiceMultipleTimes() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ));

            verifyNoMoreInteractions(oAuth2Service);
        }

        // TC08: Verify response is valid JSON

        @Test
        @DisplayName("Should return a valid JSON response")
        void shouldReturnValidJsonResponse() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            MvcResult result = mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk())
                    .andReturn();

            String responseBody = result.getResponse().getContentAsString();

            JsonNode jsonNode = objectMapper.readTree(responseBody);

            assertNotNull(jsonNode);
            assertTrue(jsonNode.isObject());
        }

        // TC09: Verify service receives the request object

        @Test
        @DisplayName("Should pass an OAuth2CodeExchangeRequest to service")
        void shouldPassRequestDtoToService() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isOk());

            verify(oAuth2Service).exchangeCode(
                    isA(OAuth2CodeExchangeRequest.class)
            );
        }

        // TC10: Verify auth code is forwarded without modification

        @Test
        @DisplayName("Should forward auth code without modification")
        void shouldForwardAuthCodeWithoutModification() throws Exception {

            String authCode = "AbC-123_XyZ";

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(mockAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest(authCode)))
                    .andExpect(status().isOk());

            verify(oAuth2Service).exchangeCode(
                    argThat((OAuth2CodeExchangeRequest request) ->
                            request != null
                                    && authCode.equals(request.authCode())
                    )
            );
        }


        // TC11: Empty authCode

        @Test
        @DisplayName("Should return 400 when authCode is empty")
        void shouldReturnBadRequestWhenAuthCodeIsEmpty() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"authCode": ""}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC12: Blank authCode

        @Test
        @DisplayName("Should return 400 when authCode contains only whitespace")
        void shouldReturnBadRequestWhenAuthCodeIsBlank() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"authCode": "   "}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC13: Null authCode

        @Test
        @DisplayName("Should return 400 when authCode is null")
        void shouldReturnBadRequestWhenAuthCodeIsNull() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"authCode": null}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC14: Missing authCode property

        @Test
        @DisplayName("Should return 400 when authCode property is missing")
        void shouldReturnBadRequestWhenAuthCodeIsMissing() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC15: Empty request body

        @Test
        @DisplayName("Should return 400 when request body is empty")
        void shouldReturnBadRequestWhenRequestBodyIsEmpty() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC16: Malformed JSON

        @Test
        @DisplayName("Should return 400 when request body contains malformed JSON")
        void shouldReturnBadRequestWhenRequestBodyIsMalformed() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"authCode":
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC17: Service should not be invoked on validation failure

        @Test
        @DisplayName("Should not invoke service when request validation fails")
        void shouldNotInvokeServiceWhenValidationFails() throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"authCode": ""}
                            """))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(oAuth2Service);
        }

        // TC18: Invalid authCode data type

        @Test
        @DisplayName("Should return 422 when authCode has an invalid data type")
        void shouldReturnBadRequestWhenAuthCodeHasInvalidDataType() throws Exception {

            String authCode = "invalid-auth-code";

            OAuth2CodeExchangeRequest codeExchangeRequest =
                    new OAuth2CodeExchangeRequest(authCode);

            when(oAuth2Service.exchangeCode(codeExchangeRequest))
                    .thenThrow(new OAuth2ExchangeCodeInvalidException());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(codeExchangeRequest)))
                    .andExpect(status().isUnprocessableContent());
        }

        // TC19: Unsupported content type

        @Test
        @DisplayName("Should return 415 when unsupported content type is provided")
        void shouldReturnUnsupportedMediaTypeWhenContentTypeIsInvalid()
                throws Exception {

            mockMvc.perform(post(URL)
                            .contentType(MediaType.TEXT_PLAIN)
                            .content("valid-oauth-code"))
                    .andExpect(status().isUnsupportedMediaType());

            verifyNoInteractions(oAuth2Service);
        }

        // TC20: Unsupported HTTP method

        @Test
        @DisplayName("Should return 405 when GET method is used")
        void shouldReturnMethodNotAllowedWhenGetMethodIsUsed()
                throws Exception {

            mockMvc.perform(
                            org.springframework.test.web.servlet.request
                                    .MockMvcRequestBuilders.get(URL))
                    .andExpect(status().isMethodNotAllowed());

            verifyNoInteractions(oAuth2Service);
        }


        // TC21: Incorrect endpoint

        @Test
        @DisplayName("Should return 404 when incorrect endpoint is requested")
        void shouldReturnNotFoundWhenEndpointIsIncorrect() throws Exception {

            mockMvc.perform(post("/api/v1/oauth2/invalid")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isNotFound());

            verifyNoInteractions(oAuth2Service);
        }

        // TC22: Unsupported HTTP method

        @Test
        @DisplayName("Should not invoke service when unsupported HTTP method is used")
        void shouldNotInvokeServiceWhenUnsupportedMethodIsUsed()
                throws Exception {

            mockMvc.perform(
                            org.springframework.test.web.servlet.request
                                    .MockMvcRequestBuilders.put(URL)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(createRequest(AUTH_CODE)))
                    .andExpect(status().isMethodNotAllowed());

            verifyNoInteractions(oAuth2Service);
        }

        // TC23: Invalid OAuth2 authorization code exception

        @Test
        @DisplayName("Should handle invalid OAuth2 authorization code exception")
        void shouldHandleInvalidOAuth2CodeException() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenThrow(new RuntimeException("Invalid authorization code"));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC24: Expired OAuth2 authorization code exception

        @Test
        @DisplayName("Should handle expired OAuth2 authorization code exception")
        void shouldHandleExpiredOAuth2CodeException() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenThrow(new RuntimeException("Authorization code expired"));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC25: OAuth2 provider authentication failure

        @Test
        @DisplayName("Should handle OAuth2 provider authentication failure")
        void shouldHandleOAuth2ProviderAuthenticationFailure() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenThrow(new RuntimeException(
                            "OAuth2 provider authentication failed"));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC26: Unexpected runtime exception

        @Test
        @DisplayName("Should return 500 when service throws unexpected exception")
        void shouldReturnInternalServerErrorWhenServiceThrowsRuntimeException()
                throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isInternalServerError());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC27: Should not return successful response on exception

        @Test
        @DisplayName("Should not return success response when service throws exception")
        void shouldNotReturnSuccessWhenServiceThrowsException()
                throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenThrow(new RuntimeException("Authentication failed"));

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().is5xxServerError())
                    .andExpect(jsonPath("$.data").doesNotExist());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }

        // TC28: Verify success response code

        @Test
        @DisplayName("Should return correct OAuth2 success response code")
        void shouldReturnCorrectOAuth2SuccessResponseCode()
                throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(createAuthResponse());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code")
                            .value(ApiSuccessCode.OAUTH2_CODE_EXCHANGED.name()));
        }

        // TC29: Verify authentication response data

        @Test
        @DisplayName("Should return correct authentication response data")
        void shouldReturnCorrectAuthenticationResponseData()
                throws Exception {

            AuthResponse response = createAuthResponse();

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(response);

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.fullName").value("Karan"))
                    .andExpect(jsonPath("$.data.email").value("user@email.com"))
                    .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                    .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"));
        }

        // TC30: Null authentication response

        @Test
        @DisplayName("Should handle null authentication response from service")
        void shouldHandleNullAuthenticationResponse() throws Exception {

            when(oAuth2Service.exchangeCode(any(OAuth2CodeExchangeRequest.class)))
                    .thenReturn(null);

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(VALID_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").doesNotExist());

            verify(oAuth2Service, times(1))
                    .exchangeCode(any(OAuth2CodeExchangeRequest.class));
        }
    }
}
