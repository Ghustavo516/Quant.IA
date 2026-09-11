package com.quantia.ms_usuario.application.usecase;

import com.quantia.ms_usuario.domain.UserDomain;

import java.util.List;

public interface ListUsersUseCase {

    List<UserDomain> list();
}
