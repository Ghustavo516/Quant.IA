package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.application.usecase.GetUserForLoginUseCase;
import com.quantia.login.domain.model.UserDomain;

import java.util.Optional;

public class GetUserForLoginUseCaseImpl implements GetUserForLoginUseCase {

    private final UserGateway userGateway;

    public GetUserForLoginUseCaseImpl(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    @Override
    public Optional<UserDomain> getUserLogin(String username) {
        return userGateway.getUserByUsername(username);
    }
}
