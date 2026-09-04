package com.quantia.login.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TokenInfoDomain {

    private final String userId;
    private final String username;
    private final LocalDateTime expiresAt;
    private boolean revoked;

    public TokenInfoDomain(String userId, String username, LocalDateTime expiresAt) {
        this.userId = userId;
        this.username = username;
        this.expiresAt = expiresAt;
    }
}
