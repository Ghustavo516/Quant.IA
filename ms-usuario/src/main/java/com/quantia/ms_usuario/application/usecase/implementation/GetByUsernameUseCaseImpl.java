package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.GetByUsernameUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.exceptions.UserNotFoundException;

public class GetByUsernameUseCaseImpl implements GetByUsernameUseCase {

    private final UserGateway gateway;

    public GetByUsernameUseCaseImpl(UserGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public UserDomain getByUsername(String username) {
        return gateway.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
