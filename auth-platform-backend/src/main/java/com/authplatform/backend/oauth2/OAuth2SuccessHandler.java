package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.exception.UserTokenNotFoundException;
import com.authplatform.backend.common.response.ApiResponse;
import com.authplatform.backend.common.response.ApiSuccessCode;
import com.authplatform.backend.config.FrontendProperties;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.entity.enums.AuthProvider;
import com.authplatform.backend.entity.enums.Role;
import com.authplatform.backend.entity.enums.Status;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserTokenRepository userTokenRepository;
    private final ObjectMapper objectMapper;
    private final UserMapper userMapper;
    private final FrontendProperties frontendProperties;

    public OAuth2SuccessHandler(
            UserRepository userRepository,
            JwtService jwtService,
            UserTokenRepository userTokenRepository,
            ObjectMapper objectMapper,
            UserMapper userMapper,
            FrontendProperties frontendProperties
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.userTokenRepository = userTokenRepository;
        this.objectMapper = objectMapper;
        this.userMapper = userMapper;
        this.frontendProperties = frontendProperties;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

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

        // Update User Fields
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
        }
        user.setProvider(AuthProvider.GOOGLE);
        if (user.getProfilePictureUrl() == null ||
                user.getProfilePictureUrl().isBlank()) {
            user.setProfilePictureUrl(picture);
        }

        // Generate authentication tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateNewRefreshToken(user);
        Instant expiryDate = jwtService.getExpiry(refreshToken).toInstant();

        // Update refresh token
        UserToken userToken = userTokenRepository
                .findByUser(user)
                .orElseThrow(UserTokenNotFoundException::new);

        userToken.setRefreshToken(refreshToken);
        userToken.setExpiryDate(expiryDate);
        userToken.setRevoked(false);
        UserToken savedUserToken = userTokenRepository.save(userToken);

        // Create AuthResponse
        AuthResponse authResponse = userMapper.toResponse(
                user,
                accessToken,
                savedUserToken.getRefreshToken(),
                savedUserToken.getExpiryDate()
        );
        // Create ApiResponse
        ApiSuccessCode code = ApiSuccessCode.OAUTH2_LOGIN_SUCCESS;

        ApiResponse<AuthResponse> res = ApiResponse.success(
                HttpStatus.OK.value(),
                code.name(),
                code.message(),
                authResponse,
                request.getRequestURI(),
                request.getRequestId()
        );

        // Return JSON response
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // merge to response
        objectMapper.writeValue(response.getWriter(), res);

        // Redirect to frontend
        response.sendRedirect(frontendProperties.url() + "/oauth2/success");
    }
}