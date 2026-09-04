package com.quantia.login.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthTokenDomain {

    private String accessToken;
    private String refreshToken;
    private String username;
    private String roleEnum;
    private String expiresAt;
    private String userId;

    public AuthTokenDomain(String accessToken, String username, String roleEnum, String expiresAt, String userId) {
        this.accessToken = accessToken;
        this.username = username;
        this.roleEnum = roleEnum;
        this.expiresAt = expiresAt;
        this.userId = userId;
    }

    public AuthTokenDomain(String accessToken, String refreshToken, String username, String roleEnum, String expiresAt, String userId) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.username = username;
        this.roleEnum = roleEnum;
        this.expiresAt = expiresAt;
        this.userId = userId;
    }
}
