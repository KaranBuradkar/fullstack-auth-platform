package com.authplatform.backend.oauth2;

import com.authplatform.backend.config.FrontendProperties;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserOAuthToken;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.entity.enums.AuthProvider;
import com.authplatform.backend.entity.enums.Role;
import com.authplatform.backend.entity.enums.Status;
import com.authplatform.backend.repository.UserOAuthTokenRepository;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OAuth2 Success Handler Unit Tests")
public class OAuth2SuccessHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserTokenRepository userTokenRepository;

    @Mock
    private FrontendProperties frontendProperties;

    @Mock
    private UserOAuthTokenRepository userOAuthTokenRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Authentication authentication;

    @Mock
    private OAuth2User oauthUser;

    @InjectMocks
    private OAuth2SuccessHandler oauth2SuccessHandler;

    private static final String EMAIL = "user@email.com";
    private static final String NAME = "Test User";
    private static final String PICTURE = "https://example.com/profile.jpg";

    private static final String REFRESH_TOKEN = "refresh-token";
    private static final String AUTH_CODE = "oauth-auth-code";

    private static final String FRONTEND_URL = "http://localhost:5173";

    private static final Instant EXPIRY =
            Instant.parse("2027-01-01T00:00:00Z");

    @BeforeEach
    void setUp() {

        // OAuth authentication
        when(authentication.getPrincipal())
                .thenReturn(oauthUser);

        when(oauthUser.getAttribute("email"))
                .thenReturn(EMAIL);

        when(oauthUser.getAttribute("name"))
                .thenReturn(NAME);

        when(oauthUser.getAttribute("picture"))
                .thenReturn(PICTURE);

        // HTTP request
        when(request.getMethod())
                .thenReturn("GET");

        when(request.getRequestURL())
                .thenReturn(new StringBuffer(
                        "http://localhost:8080/login/oauth2/code/google"
                ));

        // Refresh token generation
        when(jwtService.generateNewRefreshToken(any(User.class)))
                .thenReturn(REFRESH_TOKEN);

        when(jwtService.getExpiry(REFRESH_TOKEN))
                .thenReturn(Date.from(EXPIRY));

        // Refresh token repository defaults
        when(userTokenRepository.findByUser(any(User.class)))
                .thenReturn(Optional.empty());

        when(userTokenRepository.save(any(UserToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void mockOAuth2() {
        // OAuth2 code generation
        when(jwtService.generateOAuth2Code(any(User.class)))
                .thenReturn(AUTH_CODE);

        when(userOAuthTokenRepository.findByUser(any(User.class)))
                .thenReturn(Optional.empty());
    }

    private void mockSetup() {

        // Frontend configuration
        when(frontendProperties.url())
                .thenReturn(FRONTEND_URL);

        // OAuth code generation
        when(jwtService.generateOAuth2Code(any(User.class)))
                .thenReturn(AUTH_CODE);

        when(jwtService.getExpiry(AUTH_CODE))
                .thenReturn(Date.from(EXPIRY));

        // OAuth token repository defaults
        when(userOAuthTokenRepository.findByUser(any(User.class)))
                .thenReturn(Optional.empty());

        when(userOAuthTokenRepository.save(any(UserOAuthToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void mockNewUserCreation() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void mockExistingUser(User user) {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private User createExistingUser() {
        User user = new User();
        user.setEmail(EMAIL);
        user.setFullName(NAME);
        user.setEmailVerified(true);
        user.setProvider(AuthProvider.LOCAL);
        user.setProfilePictureUrl("https://example.com/old-profile.jpg");

        return user;
    }

    private void executeAuthentication() throws IOException {
        oauth2SuccessHandler.onAuthenticationSuccess(
                request,
                response,
                authentication
        );
    }


    // --------------------------------------------------
    // A. OAuth2 authentication and user retrieval
    // --------------------------------------------------


    // Test Case 01
    @Test
    @DisplayName("Should successfully handle OAuth2 authentication")
    void shouldSuccessfullyHandleOAuth2Authentication() throws IOException {

        mockSetup();

        mockNewUserCreation();

        executeAuthentication();

        verify(userRepository).findByEmail(EMAIL);
        verify(userRepository, times(2)).save(any(User.class));

        verify(jwtService).generateNewRefreshToken(any(User.class));
        verify(jwtService).generateOAuth2Code(any(User.class));

        verify(userTokenRepository).save(any(UserToken.class));
        verify(userOAuthTokenRepository).save(any(UserOAuthToken.class));

        verify(response).sendRedirect(
                FRONTEND_URL + "/oauth2/success?code=" + AUTH_CODE
        );
    }

    // Test Case 02
    @Test
    @DisplayName("Should extract email, name, and picture from OAuth2 user")
    void shouldExtractEmailNameAndPictureFromOAuthUser() throws IOException {

        mockSetup();

        mockNewUserCreation();

        executeAuthentication();

        verify(oauthUser).getAttribute("email");
        verify(oauthUser).getAttribute("name");
        verify(oauthUser).getAttribute("picture");
    }

    // Test Case 03
    @Test
    @DisplayName("Should find existing user by email")
    void shouldFindExistingUserByEmail() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        verify(userRepository).findByEmail(EMAIL);

        // Existing user should not be replaced with a new instance.
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertSame(existingUser, userCaptor.getValue());
    }

    // Test Case 04
    @Test
    @DisplayName("Should create a new user when email does not exist")
    void shouldCreateNewUserWhenEmailDoesNotExist() throws IOException {

        mockSetup();

        mockNewUserCreation();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        executeAuthentication();

        verify(userRepository, atLeastOnce()).findByEmail(EMAIL);
        verify(userRepository, atLeastOnce()).save(userCaptor.capture());

        assertEquals(EMAIL, userCaptor.getValue().getEmail());
    }

    // Test Case 05
    @Test
    @DisplayName("Should create new user with correct details and default attributes")
    void shouldCreateNewUserWithCorrectDetailsAndDefaultAttributes() throws IOException {

        mockSetup();

        mockNewUserCreation();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        executeAuthentication();

        verify(userRepository, atLeastOnce()).findByEmail(EMAIL);
        verify(userRepository, atLeastOnce()).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        // OAuth profile details
        assertEquals(EMAIL, savedUser.getEmail());
        assertEquals(NAME, savedUser.getFullName());
        assertEquals(PICTURE, savedUser.getProfilePictureUrl());

        // Default attributes
        assertEquals(AuthProvider.GOOGLE, savedUser.getProvider());
        assertEquals(Role.CLIENT, savedUser.getRole());
        assertEquals(Status.ACTIVE, savedUser.getStatus());
        assertTrue(savedUser.isEmailVerified());
    }

    // Test Case 06
    @Test
    @DisplayName("Should create new user with OAuth profile details")
    void shouldCreateNewUserWithOAuthProfileDetails() throws IOException {

        mockSetup();

        mockNewUserCreation();

        executeAuthentication();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository, atLeastOnce()).save(userCaptor.capture());

        User savedUser = userCaptor.getAllValues()
                .get(userCaptor.getAllValues().size() - 1);

        assertEquals(EMAIL, savedUser.getEmail());
        assertEquals(NAME, savedUser.getFullName());
        assertEquals(PICTURE, savedUser.getProfilePictureUrl());
    }

    // --------------------------------------------------
    // B. Existing user updates
    // --------------------------------------------------

    // Test Case 07
    @Test
    @DisplayName("Should verify email for existing unverified user")
    void shouldVerifyEmailForExistingUnverifiedUser() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setEmailVerified(false);

        mockExistingUser(existingUser);

        executeAuthentication();

        assertTrue(existingUser.isEmailVerified());

        verify(userRepository).save(existingUser);
    }

    // Test Case 08
    @Test
    @DisplayName("Should not change email verification for already verified user")
    void shouldNotChangeEmailVerificationForAlreadyVerifiedUser()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setEmailVerified(true);

        mockExistingUser(existingUser);

        executeAuthentication();

        assertTrue(existingUser.isEmailVerified());

        verify(userRepository).save(existingUser);
    }

    // Test Case 09
    @Test
    @DisplayName("Should update existing user's provider to Google")
    void shouldUpdateExistingUserProviderToGoogle() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setProvider(AuthProvider.LOCAL);

        mockExistingUser(existingUser);

        executeAuthentication();

        assertEquals(AuthProvider.GOOGLE, existingUser.getProvider());

        verify(userRepository).save(existingUser);
    }

    // Test Case 10
    @Test
    @DisplayName("Should preserve existing user's profile picture")
    void shouldPreserveExistingProfilePicture() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        String existingPicture =
                "https://example.com/old-profile.jpg";

        existingUser.setProfilePictureUrl(existingPicture);

        mockExistingUser(existingUser);

        executeAuthentication();

        assertEquals(
                existingPicture,
                existingUser.getProfilePictureUrl()
        );

        verify(userRepository).save(existingUser);
    }

    // --------------------------------------------------
    // B. Existing user updates - continued
    // --------------------------------------------------

    // Test Case 11
    @Test
    @DisplayName("Should update profile picture when existing picture is null")
    void shouldUpdateProfilePictureWhenExistingPictureIsNull()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setProfilePictureUrl(null);

        mockExistingUser(existingUser);

        executeAuthentication();

        assertEquals(PICTURE, existingUser.getProfilePictureUrl());

        verify(userRepository).save(existingUser);
    }

    // Test Case 12
    @Test
    @DisplayName("Should update profile picture when existing picture is blank")
    void shouldUpdateProfilePictureWhenExistingPictureIsBlank()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setProfilePictureUrl("   ");

        mockExistingUser(existingUser);

        executeAuthentication();

        assertEquals(PICTURE, existingUser.getProfilePictureUrl());

        verify(userRepository).save(existingUser);
    }

    // Test Case 13
    @Test
    @DisplayName("Should save existing user after updates")
    void shouldSaveExistingUserAfterUpdates() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();
        existingUser.setEmailVerified(false);
        existingUser.setProfilePictureUrl(null);

        mockExistingUser(existingUser);

        executeAuthentication();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository, atLeastOnce()).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertSame(existingUser, savedUser);
        assertTrue(savedUser.isEmailVerified());
        assertEquals(AuthProvider.GOOGLE, savedUser.getProvider());
        assertEquals(PICTURE, savedUser.getProfilePictureUrl());
    }

    // --------------------------------------------------
    // C. Refresh token management
    // --------------------------------------------------

    // Test Case 14
    @Test
    @DisplayName("Should generate new refresh token for user")
    void shouldGenerateNewRefreshTokenForUser() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(jwtService).generateNewRefreshToken(userCaptor.capture());

        assertSame(existingUser, userCaptor.getValue());
    }

    // Test Case 15
    @Test
    @DisplayName("Should calculate refresh token expiry date")
    void shouldCalculateRefreshTokenExpiryDate() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        verify(jwtService).getExpiry(REFRESH_TOKEN);
    }

    // Test Case 16
    @Test
    @DisplayName("Should create new user token when token does not exist")
    void shouldCreateNewUserTokenWhenTokenDoesNotExist()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        when(userTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.empty());

        ArgumentCaptor<UserToken> tokenCaptor =
                ArgumentCaptor.forClass(UserToken.class);

        executeAuthentication();

        verify(userTokenRepository).save(tokenCaptor.capture());

        UserToken savedToken = tokenCaptor.getValue();

        assertNotNull(savedToken);
        assertEquals(REFRESH_TOKEN, savedToken.getRefreshToken());
        assertEquals(EXPIRY, savedToken.getExpiryDate());
        assertFalse(savedToken.isRevoked());
    }

    // Test Case 17
    @Test
    @DisplayName("Should update existing user token")
    void shouldUpdateExistingUserToken() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        UserToken existingToken = mock(UserToken.class);

        when(userTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.of(existingToken));

        executeAuthentication();

        verify(existingToken).setRefreshToken(REFRESH_TOKEN);
        verify(existingToken).setExpiryDate(EXPIRY);
    }

    // Test Case 18
    @Test
    @DisplayName("Should reset revoked status when generating refresh token")
    void shouldResetRevokedStatusWhenGeneratingRefreshToken()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        UserToken existingToken = mock(UserToken.class);

        when(userTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.of(existingToken));

        executeAuthentication();

        verify(existingToken).setRevoked(false);
    }

    // Test Case 19
    @Test
    @DisplayName("Should save user token")
    void shouldSaveUserToken() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        ArgumentCaptor<UserToken> tokenCaptor =
                ArgumentCaptor.forClass(UserToken.class);

        executeAuthentication();

        verify(userTokenRepository).save(tokenCaptor.capture());

        assertNotNull(tokenCaptor.getValue());
        assertEquals(
                REFRESH_TOKEN,
                tokenCaptor.getValue().getRefreshToken()
        );
    }

    // --------------------------------------------------
    // D. Temporary OAuth2 code management
    // --------------------------------------------------

    // Test Case 20
    @Test
    @DisplayName("Should generate temporary OAuth2 code")
    void shouldGenerateTemporaryOAuth2Code() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(jwtService).generateOAuth2Code(userCaptor.capture());

        assertSame(existingUser, userCaptor.getValue());
    }

    // Test Case 21
    @Test
    @DisplayName("Should calculate OAuth2 code expiry date")
    void shouldCalculateOAuth2CodeExpiryDate() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        verify(jwtService).getExpiry(AUTH_CODE);
    }

    // Test Case 22
    @Test
    @DisplayName("Should create new OAuth token when token does not exist")
    void shouldCreateNewOAuthTokenWhenTokenDoesNotExist()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        when(userOAuthTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.empty());

        ArgumentCaptor<UserOAuthToken> tokenCaptor =
                ArgumentCaptor.forClass(UserOAuthToken.class);

        executeAuthentication();

        verify(userOAuthTokenRepository).save(tokenCaptor.capture());

        UserOAuthToken savedToken = tokenCaptor.getValue();

        assertNotNull(savedToken);
        assertEquals(AUTH_CODE, savedToken.getOauthCode());
        assertEquals(EXPIRY, savedToken.getExpiry());
        assertFalse(savedToken.isUsed());
    }

    // Test Case 23
    @Test
    @DisplayName("Should update existing OAuth token")
    void shouldUpdateExistingOAuthToken() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        UserOAuthToken existingToken = mock(UserOAuthToken.class);

        when(userOAuthTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.of(existingToken));

        executeAuthentication();

        verify(existingToken).setOauthCode(AUTH_CODE);
    }

    // Test Case 24
    @Test
    @DisplayName("Should update OAuth token expiry")
    void shouldUpdateOAuthTokenExpiry() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        UserOAuthToken existingToken = mock(UserOAuthToken.class);

        when(userOAuthTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.of(existingToken));

        executeAuthentication();

        verify(existingToken).setExpiry(EXPIRY);
    }

    // Test Case 25
    @Test
    @DisplayName("Should reset used status when generating new OAuth code")
    void shouldResetUsedStatusWhenGeneratingNewOAuthCode()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        UserOAuthToken existingToken = mock(UserOAuthToken.class);

        when(userOAuthTokenRepository.findByUser(existingUser))
                .thenReturn(Optional.of(existingToken));

        executeAuthentication();

        verify(existingToken).setUsed(false);
    }

    // Test Case 26
    @Test
    @DisplayName("Should save OAuth token")
    void shouldSaveOAuthToken() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        ArgumentCaptor<UserOAuthToken> tokenCaptor =
                ArgumentCaptor.forClass(UserOAuthToken.class);

        executeAuthentication();

        verify(userOAuthTokenRepository).save(tokenCaptor.capture());

        UserOAuthToken savedToken = tokenCaptor.getValue();

        assertNotNull(savedToken);
        assertEquals(AUTH_CODE, savedToken.getOauthCode());
    }

    // --------------------------------------------------
    // E. Frontend redirect and response handling
    // --------------------------------------------------

    // Test Case 27
    @Test
    @DisplayName("Should redirect to frontend with OAuth code")
    void shouldRedirectToFrontendWithOAuthCode() throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        verify(response).sendRedirect(
                FRONTEND_URL + "/oauth2/success?code=" + AUTH_CODE
        );
    }

    // Test Case 28
    @Test
    @DisplayName("Should use frontend URL from properties")
    void shouldUseFrontendUrlFromProperties() throws IOException {

        mockSetup();

        String configuredFrontendUrl = "https://my-application.com";

        when(frontendProperties.url())
                .thenReturn(configuredFrontendUrl);

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        executeAuthentication();

        verify(response).sendRedirect(
                configuredFrontendUrl + "/oauth2/success?code=" + AUTH_CODE
        );
    }

    // Test Case 29
    @Test
    @DisplayName("Should propagate IOException when redirect fails")
    void shouldPropagateIOExceptionWhenRedirectFails()
            throws IOException {

        mockSetup();

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        doThrow(new IOException("Redirect failed"))
                .when(response)
                .sendRedirect(any(String.class));

        IOException exception = assertThrows(
                IOException.class,
                this::executeAuthentication
        );

        assertEquals("Redirect failed", exception.getMessage());
    }

    // Test case 30
    @Test
    @DisplayName("Should not save OAuth token when OAuth code generation fails")
    void shouldNotSaveOAuthTokenWhenOAuthCodeGenerationFails()
            throws IOException {

        User existingUser = createExistingUser();

        mockExistingUser(existingUser);

        when(jwtService.generateOAuth2Code(any(User.class)))
                .thenThrow(new IllegalStateException(
                        "OAuth code generation failed"
                ));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                this::executeAuthentication
        );

        assertEquals(
                "OAuth code generation failed",
                exception.getMessage()
        );

        verify(userOAuthTokenRepository, never())
                .save(any(UserOAuthToken.class));

        verify(response, never())
                .sendRedirect(anyString());
    }
}
