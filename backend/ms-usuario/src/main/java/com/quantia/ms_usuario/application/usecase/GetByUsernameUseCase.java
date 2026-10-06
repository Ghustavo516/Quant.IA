package com.quantia.ms_usuario.application.usecase;

import com.quantia.ms_usuario.domain.UserDomain;

public interface GetByUsernameUseCase {

    UserDomain getByEmail(String username);
}
