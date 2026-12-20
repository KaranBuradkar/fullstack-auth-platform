package com.authplatform.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class UserOAuthToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "oauth_code", unique = true, nullable = false, length = 512)
    private String oauthCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "used", nullable = false)
    private boolean used = false;

    @Column(name = "expiry", nullable = false)
    private Instant expiry;

    public UserOAuthToken() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOauthCode() {
        return oauthCode;
    }

    public void setOauthCode(String oauthCode) {
        this.oauthCode = oauthCode;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public Instant getExpiry() {
        return expiry;
    }

    public void setExpiry(Instant expiry) {
        this.expiry = expiry;
    }

    public static UserOAuthToken of(User user, String authCode, Instant expiry, boolean used) {
        UserOAuthToken userOAuthToken = new UserOAuthToken();
        userOAuthToken.setUser(user);
        userOAuthToken.setOauthCode(authCode);
        userOAuthToken.setExpiry(expiry);
        userOAuthToken.setUsed(used);

        return userOAuthToken;
    }
}
