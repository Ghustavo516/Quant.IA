package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.usecase.LogoutUseCase;
import com.quantia.login.application.usecase.SessionTokenUseCase;

public class LogoutUseCaseImpl implements LogoutUseCase {

    private final SessionTokenUseCase sessionTokenUseCase;

    public LogoutUseCaseImpl(SessionTokenUseCase sessionTokenUseCase) {
        this.sessionTokenUseCase = sessionTokenUseCase;
    }

    @Override
    public void logout(String refreshToken) {
        sessionTokenUseCase.validateRefreshToken(refreshToken);
        sessionTokenUseCase.revokeRefreshToken(refreshToken);
    }
}
