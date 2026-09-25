package com.quantia.ms_usuario.application.usecase;

import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;

public interface UpdateUserUseCase {

    UserDomain update(Long userId, UserRequestDomain userRequestDomain);
}
