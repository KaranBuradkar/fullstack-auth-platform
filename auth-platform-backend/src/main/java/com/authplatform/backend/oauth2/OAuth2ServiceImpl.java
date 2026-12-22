package com.authplatform.backend.oauth2;

import com.authplatform.backend.common.exception.UserOAuthTokenExpiredException;
import com.authplatform.backend.dto.request.OAuth2CodeExchangeRequest;
import com.authplatform.backend.dto.response.AuthResponse;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserOAuthToken;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.exception.*;
import com.authplatform.backend.mapper.UserMapper;
import com.authplatform.backend.repository.UserOAuthTokenRepository;
import com.authplatform.backend.repository.UserRepository;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OAuth2ServiceImpl implements OAuth2Service{

    private static final Logger log = LoggerFactory.getLogger(OAuth2ServiceImpl.class);
    private final UserOAuthTokenRepository userOAuthTokenRepository;
    private final UserRepository userRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public OAuth2ServiceImpl(
            UserOAuthTokenRepository userOAuthTokenRepository,
            UserRepository userRepository,
            UserTokenRepository userTokenRepository,
            JwtService jwtService,
            UserMapper userMapper
    ) {
        this.userOAuthTokenRepository = userOAuthTokenRepository;
        this.userRepository = userRepository;
        this.userTokenRepository = userTokenRepository;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    @Override
    public AuthResponse exchangeCode(OAuth2CodeExchangeRequest request) {

        // validate is real
        if (!jwtService.isValidAndNotExpiredToken(request.authCode())) {
            log.warn("OAuth2 code is invalid or expired");
            throw new OAuth2ExchangeCodeInvalidException();
        }

        // 1. Fetch oauth2 token
        UserOAuthToken userOAuthToken = userOAuthTokenRepository
                .findByOauthCode(request.authCode())
                .orElseThrow(UserOAuthTokenNotFound::new);

        // 2. Validation
        if (userOAuthToken.isUsed()) {
            log.warn("UserOAuth token already used");
            throw new UserOAuthTokenAlreadyUsed();
        }
        if (userOAuthToken.getExpiry().isBefore(Instant.now())) {
            log.warn("UserOAuth token expired");
            throw new UserOAuthTokenExpiredException();
        }

        // 3. Mark code as used
        userOAuthToken.setUsed(true);

        // 4. Delete OAuth2 token
        userOAuthTokenRepository.delete(userOAuthToken);

        // 5. Fetch User
        String email = jwtService.getUsernameFromToken(request.authCode());
        User user = userRepository.findByEmail(email)
                .orElseThrow(UserNotFoundException::new);

        // 6. Generate access and refresh token
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateNewRefreshToken(user);
        Instant expiry = jwtService.getExpiry(refreshToken).toInstant();

        // 7. Save Refresh Token
        UserToken userToken = userTokenRepository.findByUser(user)
                .orElseThrow(UserTokenNotFoundException::new);
        userToken.setRefreshToken(refreshToken);
        userToken.setExpiryDate(expiry);
        UserToken updatedUserToken = userTokenRepository.save(userToken);

        return userMapper.toResponse(
                user, accessToken, updatedUserToken.getRefreshToken(),
                updatedUserToken.getExpiryDate());
    }
}
