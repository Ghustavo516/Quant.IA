package com.quantia.login.application.usecase;

import com.quantia.login.domain.model.AuthTokenDomain;

public interface LoginUseCase {

    AuthTokenDomain login(String username, String password);
}
