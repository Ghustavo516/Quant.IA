package com.quantia.application.usecase.ativo;

import com.quantia.domain.model.AtivoDomain;

public interface ConsultaAtivoUseCase {

    AtivoDomain consultaAtivo(Long id);

    AtivoDomain consultaAtivoByCarteiraAndUserId(Long idCarteira, Long userId);
}
