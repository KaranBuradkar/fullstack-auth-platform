package com.authplatform.backend.service;

import com.authplatform.backend.dto.response.UserTokens;
import org.springframework.stereotype.Service;

@Service
public interface RefreshTokenService {

    UserTokens rotate(String currentRefreshToken);
}
