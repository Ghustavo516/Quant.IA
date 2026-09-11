package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.GetUserUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.exceptions.UserNotFoundException;

public class GetUserUseCaseImpl implements GetUserUseCase {

    private final UserGateway userGateway;

    public GetUserUseCaseImpl(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    @Override
    public UserDomain getById(Long userId) {
        return userGateway.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
