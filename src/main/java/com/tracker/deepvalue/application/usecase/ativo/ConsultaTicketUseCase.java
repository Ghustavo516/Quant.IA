package com.tracker.deepvalue.application.usecase.ativo;

import com.tracker.deepvalue.domain.model.AtivoDomain;

public interface ConsultaTicketUseCase {

    AtivoDomain consultaAtivo(Long id);
}
