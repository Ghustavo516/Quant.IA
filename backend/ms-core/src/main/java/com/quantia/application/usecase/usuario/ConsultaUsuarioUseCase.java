package com.quantia.application.usecase.usuario;

import com.quantia.domain.model.UsuarioDomain;

public interface ConsultaUsuarioUseCase {

    UsuarioDomain consultar(Long usuarioId);
}
