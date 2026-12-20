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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2SuccessHandler.class);
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserTokenRepository userTokenRepository;
    private final FrontendProperties frontendProperties;
    private final UserOAuthTokenRepository userOAuthTokenRepository;

    public OAuth2SuccessHandler(
            UserRepository userRepository,
            JwtService jwtService,
            UserTokenRepository userTokenRepository,
            FrontendProperties frontendProperties,
            UserOAuthTokenRepository userOAuthTokenRepository
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.userTokenRepository = userTokenRepository;
        this.frontendProperties = frontendProperties;
        this.userOAuthTokenRepository = userOAuthTokenRepository;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        log.info("{} {}", request.getMethod(), request.getRequestURL());

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture");

        // Find or create user
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();

                    newUser.setEmail(email);
                    newUser.setFullName(name);
                    newUser.setProfilePictureUrl(picture);
                    newUser.setProvider(AuthProvider.GOOGLE);
                    newUser.setRole(Role.CLIENT);
                    newUser.setStatus(Status.ACTIVE);
                    newUser.setEmailVerified(true);

                    return userRepository.save(newUser);
                });

        // Update existing user
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
        }

        user.setProvider(AuthProvider.GOOGLE);

        if (user.getProfilePictureUrl() == null ||
                user.getProfilePictureUrl().isBlank()) {
            user.setProfilePictureUrl(picture);
        }

        user = userRepository.save(user);

        // Generate refresh token
        String refreshToken = jwtService.generateNewRefreshToken(user);

        Instant expiryDate =
                jwtService.getExpiry(refreshToken).toInstant();

        // Find or create UserToken
        UserToken userToken = userTokenRepository
                .findByUser(user)
                .orElse(null);

        if(userToken == null) {
            userToken = new UserToken();
            userToken.setUser(user);
        }

        userToken.setRefreshToken(refreshToken);
        userToken.setExpiryDate(expiryDate);
        userToken.setRevoked(false);

        userTokenRepository.save(userToken);

        // Generate temporary OAuth2 code
        String authCode = jwtService.generateOAuth2Code(user);

        UserOAuthToken userOAuthToken = userOAuthTokenRepository
                .findByUser(user)
                .orElse(null);

        if (userOAuthToken == null) {
            userOAuthToken = UserOAuthToken.of(
                    user,
                    authCode,
                    jwtService.getExpiry(authCode).toInstant(),
                    false
            );
        } else {
            userOAuthToken.setOauthCode(authCode);
            userOAuthToken.setExpiry(jwtService.getExpiry(authCode).toInstant());
            userOAuthToken.setUsed(false);
        }

        UserOAuthToken savedOAuthToken =
                userOAuthTokenRepository.save(userOAuthToken);

        // Redirect to frontend
        response.sendRedirect(
                frontendProperties.url()
                        + "/oauth2/success?code="
                        + savedOAuthToken.getOauthCode()
        );

    }
}