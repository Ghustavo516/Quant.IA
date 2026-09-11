package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.ListUsersUseCase;
import com.quantia.ms_usuario.domain.UserDomain;

import java.util.List;

public class ListUsersUseCaseImpl implements ListUsersUseCase {

    private final UserGateway userGateway;

    public ListUsersUseCaseImpl(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    @Override
    public List<UserDomain> list() {
        return userGateway.findAll();
    }
}
