package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.exception.UserOAuthTokenExpiredException;
import com.authplatform.backend.dto.request.OAuth2CodeExchangeRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserOAuthToken;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.exception.UserNotFoundException;
import com.authplatform.backend.exception.UserOAuthTokenAlreadyUsed;
import com.authplatform.backend.exception.UserOAuthTokenNotFound;
import com.authplatform.backend.exception.UserTokenNotFoundException;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.repository.UserOAuthTokenRepository;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OAuth2ServiceImplTest {

    @Mock
    private UserOAuthTokenRepository userOAuthTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserTokenRepository userTokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private OAuth2ServiceImpl oauth2Service;

    @Nested
    class exchangeCode {
        private OAuth2CodeExchangeRequest request;

        private UserOAuthToken userOAuthToken;

        private User user;

        private UserToken userToken;

        private AuthResponse expectedResponse;

        private final String AUTH_CODE = "valid-oauth-code";
        private final String EMAIL = "test@example.com";
        private final String ACCESS_TOKEN = "generated-access-token";
        private final String REFRESH_TOKEN = "generated-refresh-token";

        private final Instant EXPIRY =
                Instant.parse("2027-01-01T10:00:00Z");

        @BeforeEach
        void setUp() {

            request = new OAuth2CodeExchangeRequest(AUTH_CODE);

            userOAuthToken = mock(UserOAuthToken.class);

            user = mock(User.class);

            userToken = mock(UserToken.class);

            expectedResponse = mock(AuthResponse.class);
        }

        // --------------------------------------------------
        // Common successful exchange setup
        // --------------------------------------------------

        private void mockValidOAuthCode() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed())
                    .thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));
        }

        private void mockValidUser() {

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));
        }

        private void mockAccessToken() {

            when(jwtService.generateAccessToken(user))
                    .thenReturn(ACCESS_TOKEN);
        }

        private void mockRefreshToken() {

            when(jwtService.generateNewRefreshToken(user))
                    .thenReturn(REFRESH_TOKEN);

            when(jwtService.getExpiry(REFRESH_TOKEN))
                    .thenReturn(Date.from(EXPIRY));
        }

        private void mockExistingUserToken() {

            when(userTokenRepository.findByUser(user))
                    .thenReturn(Optional.of(userToken));

            when(userTokenRepository.save(userToken))
                    .thenReturn(userToken);

            when(userToken.getRefreshToken())
                    .thenReturn(REFRESH_TOKEN);

            when(userToken.getExpiryDate())
                    .thenReturn(EXPIRY);
        }

        private void mockSuccessfulExchange() {

            mockValidOAuthCode();
            mockValidUser();
            mockAccessToken();
            mockRefreshToken();
            mockExistingUserToken();

            when(userMapper.toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            )).thenReturn(expectedResponse);
        }

        // --------------------------------------------------
        // TC01: Successful OAuth2 code exchange
        // --------------------------------------------------

        @Test
        @DisplayName("Should return AuthResponse when OAuth2 code exchange is successful")
        void shouldReturnAuthResponseWhenOAuth2CodeExchangeIsSuccessful() {

            mockSuccessfulExchange();

            AuthResponse actualResponse =
                    oauth2Service.exchangeCode(request);

            assertNotNull(actualResponse);

            assertSame(expectedResponse, actualResponse);

            verify(userOAuthTokenRepository).delete(userOAuthToken);

            verify(userTokenRepository).save(userToken);

            verify(userMapper).toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            );
        }

        // --------------------------------------------------
        // TC02: Mark OAuth2 token as used
        // --------------------------------------------------

        @Test
        @DisplayName("Should mark OAuth2 token as used after successful exchange")
        void shouldMarkOAuth2TokenAsUsedAfterSuccessfulExchange() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userOAuthToken).setUsed(true);
        }

        // --------------------------------------------------
        // TC03: Delete OAuth2 token
        // --------------------------------------------------

        @Test
        @DisplayName("Should delete OAuth2 token after successful exchange")
        void shouldDeleteOAuth2TokenAfterSuccessfulExchange() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userOAuthTokenRepository, times(1))
                    .delete(userOAuthToken);
        }

        // --------------------------------------------------
        // TC04: Fetch user using extracted email
        // --------------------------------------------------

        @Test
        @DisplayName("Should fetch user using email extracted from OAuth2 code")
        void shouldFetchUserUsingEmailExtractedFromOAuth2Code() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(jwtService).getUsernameFromToken(AUTH_CODE);

            verify(userRepository).findByEmail(EMAIL);
        }

        // --------------------------------------------------
        // TC05: Generate access and refresh tokens
        // --------------------------------------------------

        @Test
        @DisplayName("Should generate access and refresh tokens successfully")
        void shouldGenerateAccessAndRefreshTokensSuccessfully() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(jwtService).generateAccessToken(user);

            verify(jwtService).generateNewRefreshToken(user);

            verify(jwtService).getExpiry(REFRESH_TOKEN);
        }

        // --------------------------------------------------
        // TC06: Update refresh token
        // --------------------------------------------------

        @Test
        @DisplayName("Should update existing UserToken with new refresh token")
        void shouldUpdateExistingUserTokenWithNewRefreshToken() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userToken).setRefreshToken(REFRESH_TOKEN);
        }

        // --------------------------------------------------
        // TC07: Update refresh token expiry
        // --------------------------------------------------

        @Test
        @DisplayName("Should update existing UserToken with new expiry date")
        void shouldUpdateExistingUserTokenWithNewExpiryDate() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userToken).setExpiryDate(EXPIRY);
        }

        // --------------------------------------------------
        // TC08: Save updated UserToken
        // --------------------------------------------------

        @Test
        @DisplayName("Should save updated UserToken successfully")
        void shouldSaveUpdatedUserTokenSuccessfully() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userTokenRepository, times(1))
                    .save(userToken);
        }

        // --------------------------------------------------
        // TC09: Verify mapper arguments
        // --------------------------------------------------

        @Test
        @DisplayName("Should pass correct user and tokens to UserMapper")
        void shouldPassCorrectUserAndTokensToUserMapper() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userMapper).toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            );
        }

        // --------------------------------------------------
        // TC10: Return mapper response
        // --------------------------------------------------

        @Test
        @DisplayName("Should return the response generated by UserMapper")
        void shouldReturnResponseGeneratedByUserMapper() {

            mockSuccessfulExchange();

            AuthResponse actualResponse =
                    oauth2Service.exchangeCode(request);

            assertSame(expectedResponse, actualResponse);
        }

        // TC11
        @Test
        @DisplayName("Should throw exception when OAuth2 code does not exist")
        void shouldThrowExceptionWhenOAuth2CodeDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserOAuthTokenNotFound.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(any(UserOAuthToken.class));
        }

        // TC12
        @Test
        @DisplayName("Should throw exception when OAuth2 code is already used")
        void shouldThrowExceptionWhenOAuth2CodeIsAlreadyUsed() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(true);

            assertThrows(
                    UserOAuthTokenAlreadyUsed.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(userOAuthToken);
        }

        // TC13
        @Test
        @DisplayName("Should throw exception when OAuth2 code is expired")
        void shouldThrowExceptionWhenOAuth2CodeIsExpired() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().minusSeconds(3600));

            assertThrows(
                    UserOAuthTokenExpiredException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(userOAuthToken);
        }

        // TC14
        @Test
        @DisplayName("Should throw already used exception when OAuth2 code is both used and expired")
        void shouldThrowAlreadyUsedExceptionWhenOAuth2CodeIsBothUsedAndExpired() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(true);

            assertThrows(
                    UserOAuthTokenAlreadyUsed.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(userOAuthToken);
        }

        // TC15
        @Test
        @DisplayName("Should throw exception when user does not exist")
        void shouldThrowExceptionWhenUserDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
        }

        // TC16
        @Test
        @DisplayName("Should throw exception when UserToken does not exist")
        void shouldThrowExceptionWhenUserTokenDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            when(jwtService.generateAccessToken(user))
                    .thenReturn(ACCESS_TOKEN);

            when(jwtService.generateNewRefreshToken(user))
                    .thenReturn(REFRESH_TOKEN);

            when(jwtService.getExpiry(REFRESH_TOKEN))
                    .thenReturn(Date.from(EXPIRY));

            when(userTokenRepository.findByUser(user))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserTokenNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
        }

        // TC17
        @Test
        @DisplayName("Should not delete OAuth2 token when it is already used")
        void shouldNotDeleteOAuth2TokenWhenItIsAlreadyUsed() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(true);

            assertThrows(
                    UserOAuthTokenAlreadyUsed.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(any(UserOAuthToken.class));
        }

        // TC18
        @Test
        @DisplayName("Should not delete OAuth2 token when it is expired")
        void shouldNotDeleteOAuth2TokenWhenItIsExpired() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().minusSeconds(3600));

            assertThrows(
                    UserOAuthTokenExpiredException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userOAuthTokenRepository, never())
                    .delete(any(UserOAuthToken.class));
        }

        // TC19
        @Test
        @DisplayName("Should not save UserToken when user does not exist")
        void shouldNotSaveUserTokenWhenUserDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
        }

        // TC20
        @Test
        @DisplayName("Should not save UserToken when UserToken record does not exist")
        void shouldNotSaveUserTokenWhenUserTokenRecordDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            when(jwtService.generateAccessToken(user))
                    .thenReturn(ACCESS_TOKEN);

            when(jwtService.generateNewRefreshToken(user))
                    .thenReturn(REFRESH_TOKEN);

            when(jwtService.getExpiry(REFRESH_TOKEN))
                    .thenReturn(Date.from(EXPIRY));

            when(userTokenRepository.findByUser(user))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserTokenNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
        }

        // TC21
        @Test
        @DisplayName("Should propagate exception when access-token generation fails")
        void shouldPropagateExceptionWhenAccessTokenGenerationFails() {

            mockValidOAuthCode();
            mockValidUser();

            when(jwtService.generateAccessToken(user))
                    .thenThrow(new RuntimeException("Access token generation failed"));

            assertThrows(
                    RuntimeException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
            verify(jwtService, never()).generateNewRefreshToken(any());
        }


        // TC22
        @Test
        @DisplayName("Should propagate exception when refresh-token generation fails")
        void shouldPropagateExceptionWhenRefreshTokenGenerationFails() {

            mockValidOAuthCode();
            mockValidUser();
            mockAccessToken();

            when(jwtService.generateNewRefreshToken(user))
                    .thenThrow(new RuntimeException("Refresh token generation failed"));

            assertThrows(
                    RuntimeException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
            verify(jwtService, never()).getExpiry(anyString());
        }

        // TC23
        @Test
        @DisplayName("Should propagate exception when refresh-token expiry extraction fails")
        void shouldPropagateExceptionWhenRefreshTokenExpiryExtractionFails() {

            mockValidOAuthCode();
            mockValidUser();
            mockAccessToken();

            when(jwtService.generateNewRefreshToken(user))
                    .thenReturn(REFRESH_TOKEN);

            when(jwtService.getExpiry(REFRESH_TOKEN))
                    .thenThrow(new RuntimeException("Expiry extraction failed"));

            assertThrows(
                    RuntimeException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, never()).save(any());
        }

        // TC24
        @Test
        @DisplayName("Should propagate exception when saving UserToken fails")
        void shouldPropagateExceptionWhenSavingUserTokenFails() {

            mockValidOAuthCode();
            mockValidUser();
            mockAccessToken();
            mockRefreshToken();

            when(userTokenRepository.findByUser(user))
                    .thenReturn(Optional.of(userToken));

            when(userTokenRepository.save(userToken))
                    .thenThrow(new RuntimeException("UserToken save failed"));

            assertThrows(
                    RuntimeException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userTokenRepository, times(1)).save(userToken);
            verify(userMapper, never()).toResponse(
                    any(), anyString(), anyString(), any()
            );
        }

        // TC25
        @Test
        @DisplayName("Should propagate exception when response mapping fails")
        void shouldPropagateExceptionWhenResponseMappingFails() {

            mockSuccessfulExchange();

            when(userMapper.toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            )).thenThrow(new RuntimeException("Response mapping failed"));

            assertThrows(
                    RuntimeException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userMapper, times(1)).toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            );
        }

        // TC26
        @Test
        @DisplayName("Should delete OAuth2 token exactly once during successful exchange")
        void shouldDeleteOAuth2TokenExactlyOnceDuringSuccessfulExchange() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userOAuthTokenRepository, times(1))
                    .delete(userOAuthToken);
        }

        // TC27
        @Test
        @DisplayName("Should save UserToken exactly once during successful exchange")
        void shouldSaveUserTokenExactlyOnceDuringSuccessfulExchange() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userTokenRepository, times(1))
                    .save(userToken);
        }

        // TC28
        @Test
        @DisplayName("Should call UserMapper exactly once during successful exchange")
        void shouldCallUserMapperExactlyOnceDuringSuccessfulExchange() {

            mockSuccessfulExchange();

            oauth2Service.exchangeCode(request);

            verify(userMapper, times(1)).toResponse(
                    user,
                    ACCESS_TOKEN,
                    REFRESH_TOKEN,
                    EXPIRY
            );
        }

        // TC29
        @Test
        @DisplayName("Should not generate tokens when user does not exist")
        void shouldNotGenerateTokensWhenUserDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(jwtService, never()).generateAccessToken(any());
            verify(jwtService, never()).generateNewRefreshToken(any());
        }

        // TC30
        @Test
        @DisplayName("Should not map response when UserToken record does not exist")
        void shouldNotMapResponseWhenUserTokenRecordDoesNotExist() {

            when(userOAuthTokenRepository.findByOauthCode(AUTH_CODE))
                    .thenReturn(Optional.of(userOAuthToken));

            when(userOAuthToken.isUsed()).thenReturn(false);

            when(userOAuthToken.getExpiry())
                    .thenReturn(Instant.now().plusSeconds(3600));

            when(jwtService.getUsernameFromToken(AUTH_CODE))
                    .thenReturn(EMAIL);

            when(userRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(user));

            when(jwtService.generateAccessToken(user))
                    .thenReturn(ACCESS_TOKEN);

            when(jwtService.generateNewRefreshToken(user))
                    .thenReturn(REFRESH_TOKEN);

            when(jwtService.getExpiry(REFRESH_TOKEN))
                    .thenReturn(Date.from(EXPIRY));

            when(userTokenRepository.findByUser(user))
                    .thenReturn(Optional.empty());

            assertThrows(
                    UserTokenNotFoundException.class,
                    () -> oauth2Service.exchangeCode(request)
            );

            verify(userMapper, never()).toResponse(
                    any(), anyString(), anyString(), any()
            );
        }
    }
}
