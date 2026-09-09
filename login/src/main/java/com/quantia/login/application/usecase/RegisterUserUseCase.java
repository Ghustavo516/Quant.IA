package com.quantia.login.application.usecase;

import com.quantia.login.infrastructure.client.dto.UserRequest;

public interface RegisterUserUseCase {

    void register(UserRequest userDomain);
}
