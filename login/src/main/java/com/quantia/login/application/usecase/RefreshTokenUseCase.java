package com.quantia.login.application.usecase;

import com.quantia.login.domain.model.AuthTokenDomain;

public interface RefreshTokenUseCase {

    AuthTokenDomain refreshToken(String refreshToken);
}
