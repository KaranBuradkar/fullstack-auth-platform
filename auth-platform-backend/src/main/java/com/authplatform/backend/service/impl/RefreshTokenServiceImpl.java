package com.authplatform.backend.service.impl;

import com.authplatform.backend.common.exception.RefreshTokenExpiredException;
import com.authplatform.backend.common.exception.RefreshTokenRevokedException;
import com.authplatform.backend.dto.response.UserTokenResponse;
import com.authplatform.backend.dto.response.UserTokens;
import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserToken;
import com.authplatform.backend.exception.UserTokenNotFoundException;
import com.authplatform.backend.repository.UserTokenRepository;
import com.authplatform.backend.security.JwtService;
import com.authplatform.backend.service.RefreshTokenService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenServiceImpl.class);

    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenServiceImpl(
            UserTokenRepository userTokenRepository,
            JwtService jwtService
    ) {
        this.userTokenRepository = userTokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    @Override
    public UserTokens rotate(String currentRefreshToken) {

        log.atInfo()
                .addKeyValue("event", "USER_REFRESH_TOKEN")
                .log("User Refresh token rotate started");

        // 1. Verify userToken already exist
        UserToken userToken = verifyRefreshToken(currentRefreshToken);

        // 2. Fetch User
        User user = userToken.getUser();

        // 3. Generate Resource of UserToken
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateNewRefreshToken(user);
        Instant expiryDate = jwtService.getExpiry(refreshToken).toInstant();

        // 4. Save User Refresh Token
        userToken.setRefreshToken(refreshToken);
        userToken.setExpiryDate(expiryDate);
        userToken.setRevoked(false);
        UserToken savedUserToken = userTokenRepository.save(userToken);

        log.atInfo()
                .addKeyValue("event", "USER_REFRESH_TOKEN")
                .log("User Refresh token rotate complete");

        return new UserTokens(
                accessToken,
                savedUserToken.getRefreshToken(),
                savedUserToken.getExpiryDate()
        );
    }

    /**
     * Verify JWT token is revoked, expired or not
     * @param token JWT Refresh Token
     * @return UserToken entity
     */
    private UserToken verifyRefreshToken(String token) {
        UserToken refreshToken = userTokenRepository
                .findByRefreshToken(token)
                .orElseThrow(UserTokenNotFoundException::new);

        if(refreshToken.isRevoked()) {
            throw new RefreshTokenRevokedException();
        }

        if(refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new RefreshTokenExpiredException();
        }

        return refreshToken;
    }
}
