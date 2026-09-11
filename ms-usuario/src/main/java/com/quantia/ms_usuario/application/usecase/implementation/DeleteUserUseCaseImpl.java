package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.DeleteUserUseCase;
import com.quantia.ms_usuario.domain.exceptions.UserNotFoundException;

public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final UserGateway userGateway;

    public DeleteUserUseCaseImpl(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    @Override
    public void delete(Long userId) {
        userGateway.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        userGateway.delete(userId);
    }
}
