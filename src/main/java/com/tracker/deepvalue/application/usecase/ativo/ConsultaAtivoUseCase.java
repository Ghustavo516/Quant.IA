package com.tracker.deepvalue.application.usecase.ativo;

import com.tracker.deepvalue.domain.model.AtivoDomain;

public interface ConsultaAtivoUseCase {

    AtivoDomain consultaAtivo(Long id);
}
