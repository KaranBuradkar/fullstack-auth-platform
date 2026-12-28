package com.authplatform.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "user_token")
public class UserToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refresh_token", unique = true, nullable = false, length = 512)
    private String refreshToken;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "expiry_in", nullable = false)
    private Instant expiryIn;

    public UserToken() {}

    public UserToken(
            String refreshToken, User user, Instant expiryIn
    ) {
        this.refreshToken = refreshToken;
        this.user = user;
        this.expiryIn = expiryIn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public Instant getExpiryIn() {
        return expiryIn;
    }

    public void setExpiryIn(Instant expiryIn) {
        this.expiryIn = expiryIn;
    }
}
