package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.usecase.SessionTokenUseCase;
import com.quantia.login.domain.model.TokenInfoDomain;

public class SessionUseCaseImpl implements SessionTokenUseCase {

    @Override
    public String generateRefreshToken(String userId, String username) {
        return "";
    }

    @Override
    public TokenInfoDomain validateRefreshToken(String token) {
        return null;
    }

    @Override
    public void revokeRefreshToken(String token) {

    }

    @Override
    public void revokeAllUserTokens(Long userId) {

    }

    @Override
    public void cleanupExpiredTokens() {

    }
}
