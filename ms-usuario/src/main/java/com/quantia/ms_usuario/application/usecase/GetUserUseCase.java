package com.quantia.ms_usuario.application.usecase;

import com.quantia.ms_usuario.domain.UserDomain;

public interface GetUserUseCase {

    UserDomain getById(Long userId);
}
