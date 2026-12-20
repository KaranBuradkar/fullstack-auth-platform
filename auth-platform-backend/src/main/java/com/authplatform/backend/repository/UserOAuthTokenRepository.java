package com.authplatform.backend.repository;

import com.authplatform.backend.entity.User;
import com.authplatform.backend.entity.UserOAuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserOAuthTokenRepository extends JpaRepository<UserOAuthToken, Long> {

    Optional<UserOAuthToken> findByOauthCode(String oauthCode);

    Optional<UserOAuthToken> findByUser(User user);
}
